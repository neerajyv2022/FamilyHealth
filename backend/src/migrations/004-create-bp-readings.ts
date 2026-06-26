import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateBpReadings1000000004000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    // Base table — TimescaleDB requires ts in the PRIMARY KEY for hypertables
    await qr.query(`
      CREATE TABLE IF NOT EXISTS bp_readings (
        id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
        subject_id          UUID        NOT NULL REFERENCES subjects(id),
        recorded_by_user_id UUID        NOT NULL REFERENCES users(id),
        ts                  TIMESTAMPTZ NOT NULL,
        systolic            SMALLINT    NOT NULL,
        diastolic           SMALLINT    NOT NULL,
        pulse               SMALLINT,
        arm                 TEXT,
        position            TEXT,
        source              TEXT        NOT NULL DEFAULT 'manual',
        photo_url           TEXT,
        note                TEXT,
        sync_id             UUID
      )
    `);

    // Convert to TimescaleDB hypertable (chunk by month)
    await qr.query(`
      SELECT create_hypertable(
        'bp_readings', 'ts',
        chunk_time_interval => INTERVAL '1 month',
        if_not_exists => TRUE
      )
    `);

    await qr.query(`
      CREATE INDEX IF NOT EXISTS idx_bp_subject_ts
        ON bp_readings(subject_id, ts DESC)
    `);

    // TimescaleDB requires unique indexes to include the partition column
    await qr.query(`
      CREATE UNIQUE INDEX IF NOT EXISTS idx_bp_sync_id
        ON bp_readings(sync_id, ts) WHERE sync_id IS NOT NULL
    `);

    // Continuous aggregate: daily BP stats per subject
    await qr.query(`
      CREATE MATERIALIZED VIEW IF NOT EXISTS bp_daily
      WITH (timescaledb.continuous) AS
      SELECT
        subject_id,
        time_bucket('1 day', ts)      AS bucket,
        AVG(systolic)                  AS avg_systolic,
        MAX(systolic)                  AS max_systolic,
        MIN(systolic)                  AS min_systolic,
        AVG(diastolic)                 AS avg_diastolic,
        MAX(diastolic)                 AS max_diastolic,
        MIN(diastolic)                 AS min_diastolic,
        AVG(pulse)                     AS avg_pulse,
        COUNT(*)                       AS reading_count
      FROM bp_readings
      GROUP BY subject_id, bucket
      WITH NO DATA
    `);

    // Auto-refresh policy: keep aggregates current, refresh hourly
    await qr.query(`
      SELECT add_continuous_aggregate_policy(
        'bp_daily',
        start_offset   => INTERVAL '3 days',
        end_offset     => INTERVAL '1 hour',
        schedule_interval => INTERVAL '1 hour',
        if_not_exists  => TRUE
      )
    `);

    // Enable columnstore compression (required by TimescaleDB 3.x before add_compression_policy)
    await qr.query(`
      ALTER TABLE bp_readings SET (
        timescaledb.compress,
        timescaledb.compress_segmentby = 'subject_id',
        timescaledb.compress_orderby = 'ts DESC'
      )
    `);

    // Compress raw chunks older than 30 days to save storage
    await qr.query(`
      SELECT add_compression_policy(
        'bp_readings',
        INTERVAL '30 days',
        if_not_exists => TRUE
      )
    `);
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(
      `SELECT remove_continuous_aggregate_policy('bp_daily', if_not_exists => TRUE)`,
    );
    await qr.query(`DROP MATERIALIZED VIEW IF EXISTS bp_daily CASCADE`);
    await qr.query(`DROP TABLE IF EXISTS bp_readings CASCADE`);
  }
}
