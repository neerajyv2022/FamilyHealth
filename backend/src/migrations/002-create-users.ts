import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateUsers1000000002000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    await qr.query(`
      CREATE TABLE IF NOT EXISTS users (
        id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
        firebase_uid  TEXT        NOT NULL UNIQUE,
        household_id  UUID        NOT NULL REFERENCES households(id),
        role          TEXT        NOT NULL DEFAULT 'owner',
        created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
      )
    `);
    await qr.query(
      `CREATE INDEX IF NOT EXISTS idx_users_firebase_uid ON users(firebase_uid)`,
    );
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(`DROP TABLE IF EXISTS users`);
  }
}
