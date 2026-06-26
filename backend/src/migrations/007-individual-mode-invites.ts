import { MigrationInterface, QueryRunner } from 'typeorm';

export class IndividualModeInvites1700000007000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    await qr.query(`
      ALTER TABLE households
        ADD COLUMN IF NOT EXISTS type TEXT NOT NULL DEFAULT 'family'
          CONSTRAINT households_type_check CHECK (type IN ('individual', 'family'))
    `);

    await qr.query(`
      CREATE TABLE IF NOT EXISTS household_invites (
        id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        household_id UUID NOT NULL REFERENCES households(id) ON DELETE CASCADE,
        invited_by   UUID NOT NULL REFERENCES users(id),
        token        TEXT NOT NULL UNIQUE,
        invitee_name TEXT,
        expires_at   TIMESTAMPTZ NOT NULL DEFAULT NOW() + INTERVAL '7 days',
        accepted_at  TIMESTAMPTZ,
        accepted_by  UUID REFERENCES users(id),
        created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
      )
    `);

    await qr.query(
      `CREATE INDEX IF NOT EXISTS idx_household_invites_token ON household_invites(token)`,
    );
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(`DROP TABLE IF EXISTS household_invites`);
    await qr.query(`ALTER TABLE households DROP COLUMN IF EXISTS type`);
  }
}
