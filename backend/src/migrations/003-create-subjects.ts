import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateSubjects1000000003000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    await qr.query(`
      CREATE TABLE IF NOT EXISTS subjects (
        id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
        household_id  UUID        NOT NULL REFERENCES households(id),
        name          TEXT        NOT NULL,
        dob           DATE,
        sex           TEXT,
        relation      TEXT,
        avatar_url    TEXT,
        archived_at   TIMESTAMPTZ,
        created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
      )
    `);
    await qr.query(
      `CREATE INDEX IF NOT EXISTS idx_subjects_household ON subjects(household_id)`,
    );
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(`DROP TABLE IF EXISTS subjects`);
  }
}
