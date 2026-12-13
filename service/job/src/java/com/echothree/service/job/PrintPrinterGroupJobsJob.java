// --------------------------------------------------------------------------------
// Copyright 2002-2026 Echo Three, LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
// --------------------------------------------------------------------------------

package com.echothree.service.job;

import com.echothree.control.user.printer.common.PrinterUtil;
import com.echothree.model.control.core.common.EntityAttributeTypes;
import com.echothree.model.control.document.common.DocumentOptions;
import com.echothree.model.control.job.common.Jobs;
import com.echothree.model.control.printer.common.PrinterOptions;
import com.echothree.model.control.printer.common.transfer.PrinterGroupJobTransfer;
import com.echothree.model.control.printer.common.transfer.PrinterGroupTransfer;
import com.echothree.model.control.printer.common.workflow.PrinterGroupJobStatusConstants;
import com.echothree.model.control.printer.common.workflow.PrinterGroupStatusConstants;
import com.echothree.model.control.printer.common.workflow.PrinterStatusConstants;
import com.echothree.model.data.printer.common.PrinterGroupJobConstants;
import com.echothree.util.common.service.job.BaseScheduledJob;
import com.echothree.util.common.transfer.Limit;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.naming.NamingException;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.JobPriority;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.SheetCollate;
import javax.print.event.PrintJobAdapter;
import javax.print.event.PrintJobEvent;

@Singleton
public class PrintPrinterGroupJobsJob
        extends BaseScheduledJob {

    private static final int PRINTER_GROUP_JOB_COUNT = 10;
    private static final long MAXIMUM_MILLISECONDS = 40 * 1000;

    /** Creates a new instance of PrintPrinterGroupJobsJob */
    public PrintPrinterGroupJobsJob() {
        super(Jobs.PRINT_PRINTER_GROUP_JOBS.name());
    }

    @Override
    @Schedule(second = "40", minute = "*", hour = "*", persistent = false)
    public void executeJob()
            throws NamingException {
        super.executeJob();
    }

    class PrintJobListener
            extends PrintJobAdapter {

        String printerGroupJobName;

        public PrintJobListener(String printerGroupJobName) {
            this.printerGroupJobName = printerGroupJobName;
        }

        // Two received under Linux and OS X, one under Windows
        @Override
        public void printDataTransferCompleted(PrintJobEvent pje) {
            log.info("Print data transfer completed for printer group job {}", printerGroupJobName);
        }

        // Never received
        @Override
        public void printJobCompleted(PrintJobEvent pje) {
            log.info("Print job completed for printer group job {}", printerGroupJobName);
        }

    }

    private Map<String, PrinterGroupTransfer> getPrinterGroups()
            throws NamingException {
        Map<String, PrinterGroupTransfer> printerGroupsMap = new HashMap<>();
        var commandForm = PrinterUtil.getHome().getGetPrinterGroupsForm();

        Set<String> options = new HashSet<>();
        options.add(PrinterOptions.PrinterGroupIncludePrinters);
        commandForm.setOptions(options);

        var commandResult = PrinterUtil.getHome().getPrinterGroups(userVisitPK, commandForm);

        if(!commandResult.getHasErrors()) {
            var executionResult = commandResult.getExecutionResult();
            var result = executionResult.getResult();
            var printerGroups = result.getPrinterGroups();

            printerGroups.forEach((printerGroup) -> {
                printerGroupsMap.put(printerGroup.getPrinterGroupName(), printerGroup);
            });
        }

        return printerGroupsMap;
    }

    private boolean setPrinterGroupJobStatus(PrinterGroupJobTransfer printerGroupJob, String workflowDestinationName)
            throws NamingException {
        var commandForm = PrinterUtil.getHome().getSetPrinterGroupJobStatusForm();

        commandForm.setPrinterGroupJobName(printerGroupJob.getPrinterGroupJobName());
        commandForm.setPrinterGroupJobStatusChoice(workflowDestinationName);

        var commandResult = PrinterUtil.getHome().setPrinterGroupJobStatus(userVisitPK, commandForm);
        var statusUpdated = !commandResult.hasErrors();

        if(!statusUpdated) {
            log.error("Could not update status for printer group job {}. {}", printerGroupJob.getPrinterGroupJobName(), commandResult);
        }

        return statusUpdated;
    }

    private PrintService locatePrintService(PrinterGroupTransfer printerGroup, DocFlavor docFlavor, PrintRequestAttributeSet printRequestAttributeSet) {
        PrintService result = null;
        var printServices = PrintServiceLookup.lookupPrintServices(docFlavor, printRequestAttributeSet);
        Set<String> printerNames = new HashSet<>(printerGroup.getPrinters().getSize());

        printerGroup.getPrinters().getList().stream()
                .filter(printer -> printer.getPrinterStatus().getWorkflowStep().getWorkflowStepName().equals(PrinterStatusConstants.WorkflowStep_ACCEPTING_JOBS))
                .forEach(printer -> printerNames.add(printer.getPrinterName()));

        for(PrintService printService : printServices) {
            if(printerNames.contains(printService.getName())) {
                result = printService;
                break;
            }
        }

        return result;
    }

    private boolean printPrinterGroupJob(PrinterGroupTransfer printerGroup, PrinterGroupJobTransfer printerGroupJob)
            throws NamingException {
        var wasPrinted = false;
        var mimeType = printerGroupJob.getDocument().getMimeType();
        var docFlavor = new DocFlavor(mimeType.getMimeTypeName(), InputStream.class.getCanonicalName());
        PrintRequestAttributeSet printRequestAttributeSet = new HashPrintRequestAttributeSet();

        printRequestAttributeSet.add(MediaSizeName.NA_LETTER);
        printRequestAttributeSet.add(new Copies(printerGroupJob.getCopies()));

        var printService = locatePrintService(printerGroup, docFlavor, printRequestAttributeSet);

        if(printService != null) {
            // Keep printer-side priority disabled because OpenJDK's Windows and Unix/IPP services omit JobPriority.
            // Echo Three already submits jobs in priority order.
            // var jobPriority = new JobPriority(printerGroupJob.getPriority());
            // if(printService.isAttributeValueSupported(jobPriority, docFlavor, printRequestAttributeSet)) {
            //     printRequestAttributeSet.add(jobPriority);
            // }

            // Keep explicit collation disabled until it is verified with the target drivers. OpenJDK can advertise
            // collation while rejecting it for InputStream formats, and Unix printing can ignore it (JDK-8345685).
            // var collated = SheetCollate.COLLATED;
            // if(printerGroupJob.getCopies() > 1 && printService.isAttributeValueSupported(collated, docFlavor, printRequestAttributeSet)) {
            //     printRequestAttributeSet.add(collated);
            // }

            var docPrintJob = printService.createPrintJob();

            docPrintJob.addPrintJobListener(new PrintJobListener(printerGroupJob.getPrinterGroupJobName()));

            try {
                InputStream inputStream = null;
                var document = printerGroupJob.getDocument();
                var entityAttributeTypeName = mimeType.getEntityAttributeType().getEntityAttributeTypeName();

                if(entityAttributeTypeName.equals(EntityAttributeTypes.BLOB.name())) {
                    inputStream = document.getBlob().getByteArrayInputStream();
                } else if(entityAttributeTypeName.equals(EntityAttributeTypes.CLOB.name())) {
                    inputStream = new ByteArrayInputStream(document.getClob().getBytes(StandardCharsets.UTF_8));
                }

                Doc doc = new SimpleDoc(inputStream, docFlavor, null);

                docPrintJob.print(doc, printRequestAttributeSet);
                wasPrinted = true;
            } catch (PrintException pe) {
                pe.printStackTrace();
            }
        } else {
            log.error("No suitable PrinterService was found for PrinterGroup " + printerGroup.getPrinterGroupName());
        }

        return setPrinterGroupJobStatus(printerGroupJob, wasPrinted ? PrinterGroupJobStatusConstants.WorkflowDestination_QUEUED_TO_PRINTED
                : PrinterGroupJobStatusConstants.WorkflowDestination_QUEUED_TO_ERRORED);
    }

    @Override
    public void execute()
            throws NamingException {
        var exitTime = startTime + MAXIMUM_MILLISECONDS;
        var commandForm = PrinterUtil.getHome().getGetPrinterGroupJobsForm();

        commandForm.setPrinterGroupJobStatusChoice(PrinterGroupJobStatusConstants.WorkflowStep_QUEUED);

        Set<String> options = new HashSet<>();
        options.add(DocumentOptions.DocumentIncludeBlob);
        options.add(DocumentOptions.DocumentIncludeClob);
        commandForm.setOptions(options);

        var queuedJobLimit = new Limit(Integer.toString(PRINTER_GROUP_JOB_COUNT));
        commandForm.setLimits(Map.of(PrinterGroupJobConstants.ENTITY_TYPE_NAME, queuedJobLimit));

        Map<String, PrinterGroupTransfer> printerGroups = null;
        var attemptedPrinterGroupJobs = new HashSet<String>();
        var queuedJobOffset = 0;
        var totalProcessedCount = 0L;

        while(System.currentTimeMillis() < exitTime) {
            queuedJobLimit.setOffset(Integer.toString(queuedJobOffset));

            var commandResult = PrinterUtil.getHome().getPrinterGroupJobs(userVisitPK, commandForm);

            if(commandResult.hasErrors()) {
                break;
            }

            var printerGroupJobs = commandResult.getResult().getPrinterGroupJobs();

            if(printerGroupJobs.isEmpty()) {
                break;
            }

            if(printerGroups == null) {
                printerGroups = getPrinterGroups();
            }

            for(var printerGroupJob : printerGroupJobs) {
                if(System.currentTimeMillis() >= exitTime) {
                    break;
                }

                var printerGroup = printerGroups.get(printerGroupJob.getPrinterGroup().getPrinterGroupName());
                var canPrint = printerGroup != null && printerGroup.getPrinterGroupStatus().getWorkflowStep().getWorkflowStepName()
                        .equals(PrinterGroupStatusConstants.WorkflowStep_QUEUEING_JOBS);

                // Jobs that leave the queue shift the next batch forward. Skip only jobs that remain queued.
                if(!canPrint || !attemptedPrinterGroupJobs.add(printerGroupJob.getPrinterGroupJobName())
                        || !printPrinterGroupJob(printerGroup, printerGroupJob)) {
                    queuedJobOffset++;
                } else {
                    totalProcessedCount++;
                }
            }

            if(printerGroupJobs.size() < PRINTER_GROUP_JOB_COUNT) {
                break;
            }
        }

        if(totalProcessedCount > 0) {
            log.info("Processed {} printer group jobs", totalProcessedCount);
        }
    }
    
}
