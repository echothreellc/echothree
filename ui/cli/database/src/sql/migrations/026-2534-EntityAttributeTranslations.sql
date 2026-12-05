-- Run before schema reconciliation on an existing installation.

START TRANSACTION;

UPDATE entitytypedetails
JOIN componentvendors ON cvnd_componentvendorid = entdt_cvnd_componentvendorid
JOIN componentvendordetails ON cvndd_componentvendordetailid = cvnd_activedetailid
SET entdt_entitytypename = 'EntityAttributeTranslation'
WHERE cvndd_componentvendorname = 'ECHO_THREE'
  AND entdt_entitytypename = 'EntityAttributeDescription';

-- Keep the allocated ID source, including IDs reserved beyond the last stored row.
UPDATE entityids
SET eid_entitytypename = 'EntityAttributeTranslation'
WHERE eid_componentvendorname = 'ECHO_THREE'
  AND eid_entitytypename = 'EntityAttributeDescription';

-- Keep command IDs so records that reference the commands carry forward.
UPDATE commanddetails
JOIN componentvendors ON cvnd_componentvendorid = cmddt_cvnd_componentvendorid
JOIN componentvendordetails ON cvndd_componentvendordetailid = cvnd_activedetailid
SET cmddt_commandname = REPLACE(cmddt_commandname, 'EntityAttributeDescription', 'EntityAttributeTranslation')
WHERE cvndd_componentvendorname = 'ECHO_THREE'
  AND cmddt_commandname IN ('CreateEntityAttributeDescription', 'EditEntityAttributeDescription', 'DeleteEntityAttributeDescription',
                           'GetEntityAttributeDescription', 'GetEntityAttributeDescriptions');

-- Rename the permission in place so party and template assignments keep their role ID.
UPDATE securityroledetails
JOIN securityrolegroups ON srg_securityrolegroupid = sroldt_srg_securityrolegroupid
JOIN securityrolegroupdetails ON srgdt_securityrolegroupdetailid = srg_activedetailid
SET sroldt_securityrolename = 'Translation'
WHERE srgdt_securityrolegroupname = 'EntityAttribute'
  AND sroldt_securityrolename = 'Description';

UPDATE securityroledescriptions
JOIN securityroles ON srol_securityroleid = srold_srol_securityroleid
JOIN securityroledetails ON sroldt_securityroledetailid = srol_activedetailid
JOIN securityrolegroups ON srg_securityrolegroupid = sroldt_srg_securityrolegroupid
JOIN securityrolegroupdetails ON srgdt_securityrolegroupdetailid = srg_activedetailid
JOIN languages ON lang_languageid = srold_lang_languageid
SET srold_description = 'Entity Attribute Translation'
WHERE srgdt_securityrolegroupname = 'EntityAttribute'
  AND sroldt_securityrolename = 'Translation'
  AND lang_languageisoname = 'en'
  AND srold_description = 'Entity Attribute Description';

COMMIT;

-- MySQL commits each ALTER separately. If interrupted, resume at the first unapplied ALTER.
ALTER TABLE entityattributedescriptions
    RENAME COLUMN enad_entityattributedescriptionid TO enatr_entityattributetranslationid,
    RENAME COLUMN enad_ena_entityattributeid TO enatr_ena_entityattributeid,
    RENAME COLUMN enad_lang_languageid TO enatr_lang_languageid,
    RENAME COLUMN enad_description TO enatr_description,
    RENAME COLUMN enad_fromtime TO enatr_fromtime,
    RENAME COLUMN enad_thrutime TO enatr_thrutime,
    RENAME TO entityattributetranslations;

ALTER TABLE entityattributetranslations
    ADD COLUMN enatr_guidancemimetypeid BIGINT NULL,
    ADD COLUMN enatr_guidance LONGTEXT NULL,
    ADD INDEX index4_idx (enatr_guidancemimetypeid, enatr_thrutime),
    ADD CONSTRAINT enatr_guidancemimetypeid_fk FOREIGN KEY (enatr_guidancemimetypeid)
        REFERENCES mimetypes (mtyp_mimetypeid) ON DELETE CASCADE;
