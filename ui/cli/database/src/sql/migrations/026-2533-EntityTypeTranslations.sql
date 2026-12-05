-- Run before schema reconciliation on an existing installation.

START TRANSACTION;

UPDATE entitytypedetails
JOIN componentvendors ON cvnd_componentvendorid = entdt_cvnd_componentvendorid
JOIN componentvendordetails ON cvndd_componentvendordetailid = cvnd_activedetailid
SET entdt_entitytypename = 'EntityTypeTranslation'
WHERE cvndd_componentvendorname = 'ECHO_THREE'
  AND entdt_entitytypename = 'EntityTypeDescription';

-- Keep the allocated ID source, including IDs reserved beyond the last stored row.
UPDATE entityids
SET eid_entitytypename = 'EntityTypeTranslation'
WHERE eid_componentvendorname = 'ECHO_THREE'
  AND eid_entitytypename = 'EntityTypeDescription';

-- Keep command IDs so records that reference the commands carry forward.
UPDATE commanddetails
JOIN componentvendors ON cvnd_componentvendorid = cmddt_cvnd_componentvendorid
JOIN componentvendordetails ON cvndd_componentvendordetailid = cvnd_activedetailid
SET cmddt_commandname = REPLACE(cmddt_commandname, 'EntityTypeDescription', 'EntityTypeTranslation')
WHERE cvndd_componentvendorname = 'ECHO_THREE'
  AND cmddt_commandname IN ('CreateEntityTypeDescription', 'EditEntityTypeDescription', 'DeleteEntityTypeDescription',
                           'GetEntityTypeDescription', 'GetEntityTypeDescriptions');

-- Rename the permission in place so party and template assignments keep their role ID.
UPDATE securityroledetails
JOIN securityrolegroups ON srg_securityrolegroupid = sroldt_srg_securityrolegroupid
JOIN securityrolegroupdetails ON srgdt_securityrolegroupdetailid = srg_activedetailid
SET sroldt_securityrolename = 'Translation'
WHERE srgdt_securityrolegroupname = 'EntityType'
  AND sroldt_securityrolename = 'Description';

UPDATE securityroledescriptions
JOIN securityroles ON srol_securityroleid = srold_srol_securityroleid
JOIN securityroledetails ON sroldt_securityroledetailid = srol_activedetailid
JOIN securityrolegroups ON srg_securityrolegroupid = sroldt_srg_securityrolegroupid
JOIN securityrolegroupdetails ON srgdt_securityrolegroupdetailid = srg_activedetailid
JOIN languages ON lang_languageid = srold_lang_languageid
SET srold_description = 'Entity Type Translation'
WHERE srgdt_securityrolegroupname = 'EntityType'
  AND sroldt_securityrolename = 'Translation'
  AND lang_languageisoname = 'en'
  AND srold_description = 'Entity Type Description';

COMMIT;

-- MySQL commits each ALTER separately. If interrupted, resume at the first unapplied ALTER.
ALTER TABLE entitytypedescriptions
    RENAME COLUMN entd_entitytypedescriptionid TO enttr_entitytypetranslationid,
    RENAME COLUMN entd_ent_entitytypeid TO enttr_ent_entitytypeid,
    RENAME COLUMN entd_lang_languageid TO enttr_lang_languageid,
    RENAME COLUMN entd_description TO enttr_description,
    RENAME COLUMN entd_fromtime TO enttr_fromtime,
    RENAME COLUMN entd_thrutime TO enttr_thrutime,
    RENAME TO entitytypetranslations;

ALTER TABLE entitytypetranslations
    ADD COLUMN enttr_guidancemimetypeid BIGINT NULL,
    ADD COLUMN enttr_guidance LONGTEXT NULL,
    ADD INDEX index3_idx (enttr_ent_entitytypeid, enttr_thrutime),
    ADD INDEX index4_idx (enttr_guidancemimetypeid, enttr_thrutime),
    ADD CONSTRAINT enttr_guidancemimetypeid_fk FOREIGN KEY (enttr_guidancemimetypeid)
        REFERENCES mimetypes (mtyp_mimetypeid) ON DELETE CASCADE;
