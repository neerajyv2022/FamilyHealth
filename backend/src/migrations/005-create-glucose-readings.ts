import { MigrationInterface, QueryRunner } from 'typeorm';

export class CreateGlucoseReadings1000000005000 implements MigrationInterface {
  async up(qr: QueryRunner): Promise<void> {
    await qr.query(`
      CREATE TABLE IF NOT EXISTS glucose_readings (
        id                  UUID        NOT NULL DEFAULT gen_random_uuid(),
        subject_id          UUID        NOT NULL REFERENCES subjects(id),
        recorded_by_user_id UUID        NOT NULL REFERENCES users(id),
        ts                  TIMESTAMPTZ NOT NULL,
        value_mgdl          NUMERIC(6,2) NOT NULL,
        meal_context        TEXT        NOT NULL,
        source              TEXT        NOT NULL DEFAULT 'manual',
        photo_url           TEXT,
        note                TEXT,
        sync_id             UUID,
        CONSTRAINT chk_meal_context CHECK (
          meal_context IN ('fasting','pre_meal','post_meal','random','bedtime')
        )
      )
    `);

    await qr.query(`
      SELECT create_hypertable(
        'glucose_readings', 'ts',
        chunk_time_interval => INTERVAL '1 month',
        if_not_exists => TRUE
      )
    `);

    await qr.query(`
      CREATE INDEX IF NOT EXISTS idx_glucose_subject_ts
        ON glucose_readings(subject_id, ts DESC)
    `);

    // TimescaleDB requires unique indexes to include the partition column
    await qr.query(`
      CREATE UNIQUE INDEX IF NOT EXISTS idx_glucose_sync_id
        ON glucose_readings(sync_id, ts) WHERE sync_id IS NOT NULL
    `);

    // Continuous aggregate: daily glucose stats per subject per meal_context
    await qr.query(`
      CREATE MATERIALIZED VIEW IF NOT EXISTS glucose_daily
      WITH (timescaledb.continuous) AS
      SELECT
        subject_id,
        meal_context,
        time_bucket('1 day', ts)      AS bucket,
        AVG(value_mgdl)               AS avg_value,
        MAX(value_mgdl)               AS max_value,
        MIN(value_mgdl)               AS min_value,
        COUNT(*)                      AS reading_count
      FROM glucose_readings
      GROUP BY subject_id, meal_context, bucket
      WITH NO DATA
    `);

    await qr.query(`
      SELECT add_continuous_aggregate_policy(
        'glucose_daily',
        start_offset      => INTERVAL '3 days',
        end_offset        => INTERVAL '1 hour',
        schedule_interval => INTERVAL '1 hour',
        if_not_exists     => TRUE
      )
    `);

    // Enable columnstore compression (required by TimescaleDB 3.x before add_compression_policy)
    await qr.query(`
      ALTER TABLE glucose_readings SET (
        timescaledb.compress,
        timescaledb.compress_segmentby = 'subject_id',
        timescaledb.compress_orderby = 'ts DESC'
      )
    `);

    await qr.query(`
      SELECT add_compression_policy(
        'glucose_readings',
        INTERVAL '30 days',
        if_not_exists => TRUE
      )
    `);
  }

  async down(qr: QueryRunner): Promise<void> {
    await qr.query(
      `SELECT remove_continuous_aggregate_policy('glucose_daily', if_not_exists => TRUE)`,
    );
    await qr.query(`DROP MATERIALIZED VIEW IF EXISTS glucose_daily CASCADE`);
    await qr.query(`DROP TABLE IF EXISTS glucose_readings CASCADE`);
  }
}
