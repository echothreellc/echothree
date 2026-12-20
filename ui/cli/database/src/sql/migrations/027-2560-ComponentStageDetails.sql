CREATE TABLE componentstagedetails (
    cstgdt_componentstagedetailid BIGINT NOT NULL,
    cstgdt_cstg_componentstageid BIGINT NOT NULL,
    cstgdt_componentstagename VARCHAR(40) NOT NULL,
    cstgdt_description VARCHAR(132) NOT NULL,
    cstgdt_relativeage INT NOT NULL,
    cstgdt_fromtime BIGINT NOT NULL,
    cstgdt_thrutime BIGINT NOT NULL,
    PRIMARY KEY (cstgdt_componentstagedetailid),
    UNIQUE KEY index1_idx (cstgdt_cstg_componentstageid, cstgdt_thrutime),
    UNIQUE KEY index2_idx (cstgdt_componentstagename, cstgdt_thrutime),
    CONSTRAINT cstgdt_cstg_componentstageid_fk FOREIGN KEY (cstgdt_cstg_componentstageid)
        REFERENCES componentstages (cstg_componentstageid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE componentstages
    ADD COLUMN cstg_activedetailid BIGINT NULL,
    ADD COLUMN cstg_lastdetailid BIGINT NULL;

START TRANSACTION;

INSERT INTO componentstagedetails (
    cstgdt_componentstagedetailid, cstgdt_cstg_componentstageid, cstgdt_componentstagename,
    cstgdt_description, cstgdt_relativeage, cstgdt_fromtime, cstgdt_thrutime
)
SELECT cstg_componentstageid, cstg_componentstageid, cstg_componentstagename,
       cstg_description, cstg_relativeage, 0, 9223372036854775807
FROM componentstages;

UPDATE componentstages
SET cstg_activedetailid = cstg_componentstageid,
    cstg_lastdetailid = cstg_componentstageid;

-- Keep the detail allocator at or above both the migrated IDs and the parent allocation.
INSERT INTO entityids (eid_componentvendorname, eid_entitytypename, eid_lastentityid)
SELECT 'ECHO_THREE', 'ComponentStageDetail',
       GREATEST(COALESCE(MAX(cstgdt_componentstagedetailid), 0),
                COALESCE((SELECT eid_lastentityid
                          FROM entityids
                          WHERE eid_componentvendorname = 'ECHO_THREE'
                            AND eid_entitytypename = 'ComponentStage'), 0))
FROM componentstagedetails;

COMMIT;

ALTER TABLE componentstages
    DROP INDEX componentstagename_idx,
    DROP COLUMN cstg_componentstagename,
    DROP COLUMN cstg_description,
    DROP COLUMN cstg_relativeage,
    ADD UNIQUE KEY activedetailid_idx (cstg_activedetailid),
    ADD UNIQUE KEY lastdetailid_idx (cstg_lastdetailid),
    ADD CONSTRAINT cstg_activedetailid_fk FOREIGN KEY (cstg_activedetailid)
        REFERENCES componentstagedetails (cstgdt_componentstagedetailid) ON DELETE CASCADE,
    ADD CONSTRAINT cstg_lastdetailid_fk FOREIGN KEY (cstg_lastdetailid)
        REFERENCES componentstagedetails (cstgdt_componentstagedetailid) ON DELETE CASCADE;
