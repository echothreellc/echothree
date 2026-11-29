ALTER TABLE partyentitytypes
    ADD COLUMN pent_confirmremove BIT(1) NULL AFTER pent_confirmdelete;

BEGIN;
UPDATE partyentitytypes
SET pent_confirmremove = b'1'
WHERE pent_confirmremove IS NULL;
COMMIT;

ALTER TABLE partyentitytypes
    MODIFY COLUMN pent_confirmremove BIT(1) NOT NULL;
