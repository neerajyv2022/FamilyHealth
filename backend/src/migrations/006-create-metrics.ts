import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateMetrics1000000006000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    // Generic firehose for Health Connect P1 data (steps, HR, sleep, SpO2, weight, etc.)
    // BP and glucose get typed tables; everything else lands here.
    await qr.query(`
      CREATE TABLE IF NOT EXISTS metrics (
        subject_id   UUID        NOT NULL REFERENCES subjects(id),
        metric_type  TEXT        NOT NULL,
        value        JSONB       NOT NULL,
        ts           TIMESTAMPTZ NOT NULL,
        source       TEXT        NOT NULL DEFAULT 'health_connect'
      )
    `);

    await qr.query(`
      SELECT create_hypertable(
        'metrics', 'ts',
        chunk_time_interval => INTERVAL '1 month',
        if_not_exists => TRUE
      )
    `);

    await qr.query(`
      CREATE INDEX IF NOT EXISTS idx_metrics_subject_type_ts
        ON metrics(subject_id, metric_type, ts DESC)
    `);
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(`DROP TABLE IF EXISTS metrics CASCADE`);
  }
}
