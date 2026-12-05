-- Run before schema reconciliation on an existing installation.

START TRANSACTION;

UPDATE entitytypedetails
JOIN componentvendors ON cvnd_componentvendorid = entdt_cvnd_componentvendorid
JOIN componentvendordetails ON cvndd_componentvendordetailid = cvnd_activedetailid
SET entdt_entitytypename = 'EntityListItemTranslation'
WHERE cvndd_componentvendorname = 'ECHO_THREE'
  AND entdt_entitytypename = 'EntityListItemDescription';

-- Keep the allocated ID source, including IDs reserved beyond the last stored row.
UPDATE entityids
SET eid_entitytypename = 'EntityListItemTranslation'
WHERE eid_componentvendorname = 'ECHO_THREE'
  AND eid_entitytypename = 'EntityListItemDescription';

-- Keep command IDs so records that reference the commands carry forward.
UPDATE commanddetails
JOIN componentvendors ON cvnd_componentvendorid = cmddt_cvnd_componentvendorid
JOIN componentvendordetails ON cvndd_componentvendordetailid = cvnd_activedetailid
SET cmddt_commandname = REPLACE(cmddt_commandname, 'EntityListItemDescription', 'EntityListItemTranslation')
WHERE cvndd_componentvendorname = 'ECHO_THREE'
  AND cmddt_commandname IN ('CreateEntityListItemDescription', 'EditEntityListItemDescription', 'DeleteEntityListItemDescription',
                           'GetEntityListItemDescription', 'GetEntityListItemDescriptions');

-- Rename the permission in place so party and template assignments keep their role ID.
UPDATE securityroledetails
JOIN securityrolegroups ON srg_securityrolegroupid = sroldt_srg_securityrolegroupid
JOIN securityrolegroupdetails ON srgdt_securityrolegroupdetailid = srg_activedetailid
SET sroldt_securityrolename = 'Translation'
WHERE srgdt_securityrolegroupname = 'EntityListItem'
  AND sroldt_securityrolename = 'Description';

UPDATE securityroledescriptions
JOIN securityroles ON srol_securityroleid = srold_srol_securityroleid
JOIN securityroledetails ON sroldt_securityroledetailid = srol_activedetailid
JOIN securityrolegroups ON srg_securityrolegroupid = sroldt_srg_securityrolegroupid
JOIN securityrolegroupdetails ON srgdt_securityrolegroupdetailid = srg_activedetailid
JOIN languages ON lang_languageid = srold_lang_languageid
SET srold_description = 'Entity List Item Translation'
WHERE srgdt_securityrolegroupname = 'EntityListItem'
  AND sroldt_securityrolename = 'Translation'
  AND lang_languageisoname = 'en'
  AND srold_description = 'Entity List Item Description';

COMMIT;

-- MySQL commits each ALTER separately. If interrupted, resume at the first unapplied ALTER.
ALTER TABLE entitylistitemdescriptions
    RENAME COLUMN elid_entitylistitemdescriptionid TO elitr_entitylistitemtranslationid,
    RENAME COLUMN elid_eli_entitylistitemid TO elitr_eli_entitylistitemid,
    RENAME COLUMN elid_lang_languageid TO elitr_lang_languageid,
    RENAME COLUMN elid_description TO elitr_description,
    RENAME COLUMN elid_fromtime TO elitr_fromtime,
    RENAME COLUMN elid_thrutime TO elitr_thrutime,
    RENAME TO entitylistitemtranslations;

ALTER TABLE entitylistitemtranslations
    ADD COLUMN elitr_guidancemimetypeid BIGINT NULL,
    ADD COLUMN elitr_guidance LONGTEXT NULL,
    ADD INDEX index4_idx (elitr_guidancemimetypeid, elitr_thrutime),
    ADD CONSTRAINT elitr_guidancemimetypeid_fk FOREIGN KEY (elitr_guidancemimetypeid)
        REFERENCES mimetypes (mtyp_mimetypeid) ON DELETE CASCADE;
