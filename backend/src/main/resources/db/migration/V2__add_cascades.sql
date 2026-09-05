ALTER TABLE wedding_members
DROP FOREIGN KEY fk_wedding_members_wedding;

ALTER TABLE wedding_members
    ADD CONSTRAINT fk_wedding_members_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;


ALTER TABLE member_invitations
DROP FOREIGN KEY fk_member_invitations_wedding;

ALTER TABLE member_invitations
    ADD CONSTRAINT fk_member_invitations_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;

ALTER TABLE tasks
DROP FOREIGN KEY fk_tasks_wedding;

ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;

ALTER TABLE tasks
DROP FOREIGN KEY fk_tasks_assigned_member;

ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_assigned_member
        FOREIGN KEY (assigned_member_id) REFERENCES wedding_members(id)
            ON DELETE SET NULL;


ALTER TABLE budget_items
DROP FOREIGN KEY fk_budget_items_wedding;

ALTER TABLE budget_items
    ADD CONSTRAINT fk_budget_items_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;


ALTER TABLE guest_groups
DROP FOREIGN KEY fk_guest_groups_wedding;

ALTER TABLE guest_groups
    ADD CONSTRAINT fk_guest_groups_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;


ALTER TABLE wedding_tables
DROP FOREIGN KEY fk_wedding_tables_wedding;

ALTER TABLE wedding_tables
    ADD CONSTRAINT fk_wedding_tables_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;


ALTER TABLE guests
DROP FOREIGN KEY fk_guests_wedding;

ALTER TABLE guests
    ADD CONSTRAINT fk_guests_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;

ALTER TABLE guests
DROP FOREIGN KEY fk_guests_group;

ALTER TABLE guests
    ADD CONSTRAINT fk_guests_group
        FOREIGN KEY (group_id) REFERENCES guest_groups(id)
            ON DELETE SET NULL;

ALTER TABLE guests
DROP FOREIGN KEY fk_guests_table;

ALTER TABLE guests
    ADD CONSTRAINT fk_guests_table
        FOREIGN KEY (table_id) REFERENCES wedding_tables(id)
            ON DELETE SET NULL;


ALTER TABLE online_invitations
DROP FOREIGN KEY fk_online_invitations_wedding;

ALTER TABLE online_invitations
    ADD CONSTRAINT fk_online_invitations_wedding
        FOREIGN KEY (wedding_id) REFERENCES weddings(id)
            ON DELETE CASCADE;