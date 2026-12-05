import { MigrationInterface, QueryRunner } from 'typeorm';

export class AddUserDisplayName1700000008000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    await qr.query(`
      ALTER TABLE users
        ADD COLUMN IF NOT EXISTS display_name TEXT NOT NULL DEFAULT 'Family member'
    `);
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(`ALTER TABLE users DROP COLUMN IF EXISTS display_name`);
  }
}
