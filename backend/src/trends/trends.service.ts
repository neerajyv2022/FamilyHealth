import {
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { InjectDataSource, InjectRepository } from '@nestjs/typeorm';
import { DataSource, Repository } from 'typeorm';
import { Subject } from '../subjects/entities/subject.entity';

export enum TrendRange {
  Week = 'week',
  Month = 'month',
  Quarter = 'quarter',
  Year = 'year',
}

const GLUCOSE_MEAL_CONTEXTS = new Set([
  'fasting',
  'pre_meal',
  'post_meal',
  'random',
  'bedtime',
]);

export interface BpTrendPoint {
  bucket: string;
  avgSystolic: number;
  maxSystolic: number;
  minSystolic: number;
  avgDiastolic: number;
  maxDiastolic: number;
  minDiastolic: number;
  avgPulse: number | null;
  readingCount: number;
}

export interface GlucoseTrendPoint {
  bucket: string;
  mealContext: string;
  avgValue: number;
  maxValue: number;
  minValue: number;
  readingCount: number;
}

@Injectable()
export class TrendsService {
  constructor(
    @InjectDataSource() private readonly dataSource: DataSource,
    @InjectRepository(Subject)
    private readonly subjectRepo: Repository<Subject>,
  ) {}

  private async assertOwnership(
    subjectId: string,
    householdId: string,
  ): Promise<void> {
    const subject = await this.subjectRepo.findOne({
      where: { id: subjectId },
    });
    if (!subject) throw new NotFoundException('Subject not found');
    if (subject.householdId !== householdId) throw new ForbiddenException();
  }

  async getBpTrend(
    subjectId: string,
    householdId: string,
    range: TrendRange,
  ): Promise<BpTrendPoint[]> {
    await this.assertOwnership(subjectId, householdId);

    if (range === TrendRange.Week) {
      // Raw readings for the last 7 days — fast, no aggregate overhead
      const rows: Array<Record<string, unknown>> =
        await this.dataSource.query(
          `SELECT
            ts::date AS bucket,
            ROUND(AVG(systolic)::numeric, 1)   AS avg_systolic,
            MAX(systolic)                       AS max_systolic,
            MIN(systolic)                       AS min_systolic,
            ROUND(AVG(diastolic)::numeric, 1)  AS avg_diastolic,
            MAX(diastolic)                      AS max_diastolic,
            MIN(diastolic)                      AS min_diastolic,
            ROUND(AVG(pulse)::numeric, 1)      AS avg_pulse,
            COUNT(*)                            AS reading_count
          FROM bp_readings
          WHERE subject_id = $1
            AND ts >= NOW() - INTERVAL '7 days'
          GROUP BY bucket
          ORDER BY bucket ASC`,
          [subjectId],
        );
      return rows.map((r) => this.mapBpRow(r));
    }

    // For month/quarter/year: query continuous aggregate bp_daily.
    // UNION ALL with today's raw readings to cover the current (not yet aggregated) day.
    const intervalMap: Record<TrendRange, string> = {
      [TrendRange.Week]: '7 days',
      [TrendRange.Month]: '30 days',
      [TrendRange.Quarter]: '90 days',
      [TrendRange.Year]: '365 days',
    };
    const interval = intervalMap[range];

    const rows: Array<Record<string, unknown>> = await this.dataSource.query(
      `SELECT
          bucket,
          ROUND(avg_systolic::numeric, 1)   AS avg_systolic,
          max_systolic,
          min_systolic,
          ROUND(avg_diastolic::numeric, 1)  AS avg_diastolic,
          max_diastolic,
          min_diastolic,
          ROUND(avg_pulse::numeric, 1)      AS avg_pulse,
          reading_count
       FROM bp_daily
       WHERE subject_id = $1
         AND bucket >= NOW() - $2::interval
         AND bucket < date_trunc('day', NOW())

       UNION ALL

       SELECT
          date_trunc('day', NOW())::date   AS bucket,
          ROUND(AVG(systolic)::numeric, 1) AS avg_systolic,
          MAX(systolic)                    AS max_systolic,
          MIN(systolic)                    AS min_systolic,
          ROUND(AVG(diastolic)::numeric,1) AS avg_diastolic,
          MAX(diastolic)                   AS max_diastolic,
          MIN(diastolic)                   AS min_diastolic,
          ROUND(AVG(pulse)::numeric, 1)    AS avg_pulse,
          COUNT(*)                         AS reading_count
       FROM bp_readings
       WHERE subject_id = $1
         AND ts >= date_trunc('day', NOW())
       GROUP BY 1
       HAVING COUNT(*) > 0

       ORDER BY bucket ASC`,
      [subjectId, interval],
    );

    return rows.map((r) => this.mapBpRow(r));
  }

  async getGlucoseTrend(
    subjectId: string,
    householdId: string,
    range: TrendRange,
    mealContext?: string,
  ): Promise<GlucoseTrendPoint[]> {
    await this.assertOwnership(subjectId, householdId);
    if (mealContext && !GLUCOSE_MEAL_CONTEXTS.has(mealContext)) return [];

    if (range === TrendRange.Week) {
      const params: unknown[] = [subjectId, '7 days'];
      let mealContextClause = '';
      if (mealContext) {
        params.push(mealContext);
        mealContextClause = 'AND meal_context = $3';
      }
      const rows: Array<Record<string, unknown>> =
        await this.dataSource.query(
          `SELECT
            ts::date                              AS bucket,
            meal_context,
            ROUND(AVG(value_mgdl)::numeric, 1)  AS avg_value,
            MAX(value_mgdl)                       AS max_value,
            MIN(value_mgdl)                       AS min_value,
            COUNT(*)                              AS reading_count
          FROM glucose_readings
          WHERE subject_id = $1
            AND ts >= NOW() - $2::interval
            ${mealContextClause}
          GROUP BY bucket, meal_context
          ORDER BY bucket ASC, meal_context ASC`,
          params,
        );
      return rows.map((r) => this.mapGlucoseRow(r));
    }

    const intervalMap: Record<TrendRange, string> = {
      [TrendRange.Week]: '7 days',
      [TrendRange.Month]: '30 days',
      [TrendRange.Quarter]: '90 days',
      [TrendRange.Year]: '365 days',
    };
    const interval = intervalMap[range];
    const params: unknown[] = [subjectId, interval];
    let mealContextClause = '';
    if (mealContext) {
      params.push(mealContext);
      mealContextClause = 'AND meal_context = $3';
    }

    const rows: Array<Record<string, unknown>> = await this.dataSource.query(
      `SELECT
          bucket,
          meal_context,
          ROUND(avg_value::numeric, 1) AS avg_value,
          max_value,
          min_value,
          reading_count
       FROM glucose_daily
       WHERE subject_id = $1
         AND bucket >= NOW() - $2::interval
         AND bucket < date_trunc('day', NOW())
         ${mealContextClause}

       UNION ALL

       SELECT
          date_trunc('day', NOW())::date         AS bucket,
          meal_context,
          ROUND(AVG(value_mgdl)::numeric, 1)    AS avg_value,
          MAX(value_mgdl)                         AS max_value,
          MIN(value_mgdl)                         AS min_value,
          COUNT(*)                                AS reading_count
       FROM glucose_readings
       WHERE subject_id = $1
         AND ts >= date_trunc('day', NOW())
         ${mealContextClause}
       GROUP BY 1, meal_context
       HAVING COUNT(*) > 0

       ORDER BY bucket ASC, meal_context ASC`,
      params,
    );

    return rows.map((r) => this.mapGlucoseRow(r));
  }

  private mapBpRow(r: Record<string, unknown>): BpTrendPoint {
    return {
      bucket: String(r['bucket']),
      avgSystolic: Number(r['avg_systolic']),
      maxSystolic: Number(r['max_systolic']),
      minSystolic: Number(r['min_systolic']),
      avgDiastolic: Number(r['avg_diastolic']),
      maxDiastolic: Number(r['max_diastolic']),
      minDiastolic: Number(r['min_diastolic']),
      avgPulse: r['avg_pulse'] != null ? Number(r['avg_pulse']) : null,
      readingCount: Number(r['reading_count']),
    };
  }

  private mapGlucoseRow(r: Record<string, unknown>): GlucoseTrendPoint {
    return {
      bucket: String(r['bucket']),
      mealContext: String(r['meal_context']),
      avgValue: Number(r['avg_value']),
      maxValue: Number(r['max_value']),
      minValue: Number(r['min_value']),
      readingCount: Number(r['reading_count']),
    };
  }
}
