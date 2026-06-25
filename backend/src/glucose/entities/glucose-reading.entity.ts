import {
  Column,
  Entity,
  JoinColumn,
  ManyToOne,
  PrimaryGeneratedColumn,
} from 'typeorm';
import { Subject } from '../../subjects/entities/subject.entity';
import { User } from '../../auth/entities/user.entity';

export const MEAL_CONTEXTS = [
  'fasting',
  'pre_meal',
  'post_meal',
  'random',
  'bedtime',
] as const;
export type MealContext = (typeof MEAL_CONTEXTS)[number];

@Entity('glucose_readings')
export class GlucoseReading {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column({ name: 'subject_id', type: 'uuid' })
  subjectId: string;

  @Column({ name: 'recorded_by_user_id', type: 'uuid' })
  recordedByUserId: string;

  @Column({ type: 'timestamptz' })
  ts: Date;

  @Column({ name: 'value_mgdl', type: 'numeric', precision: 6, scale: 2 })
  valueMgdl: number;

  @Column({ name: 'meal_context', type: 'text' })
  mealContext: MealContext;

  @Column({ type: 'text', default: 'manual' })
  source: string;

  @Column({ name: 'photo_url', type: 'text', nullable: true })
  photoUrl: string | null;

  @Column({ type: 'text', nullable: true })
  note: string | null;

  @Column({ name: 'sync_id', type: 'uuid', unique: true, nullable: true })
  syncId: string | null;

  @ManyToOne(() => Subject)
  @JoinColumn({ name: 'subject_id' })
  subject: Subject;

  @ManyToOne(() => User)
  @JoinColumn({ name: 'recorded_by_user_id' })
  recordedBy: User;
}
