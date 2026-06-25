import {
  Column,
  Entity,
  JoinColumn,
  ManyToOne,
  PrimaryGeneratedColumn,
} from 'typeorm';
import { Subject } from '../../subjects/entities/subject.entity';
import { User } from '../../auth/entities/user.entity';

@Entity('bp_readings')
export class BpReading {
  @PrimaryGeneratedColumn('uuid')
  id: string;

  @Column({ name: 'subject_id', type: 'uuid' })
  subjectId: string;

  @Column({ name: 'recorded_by_user_id', type: 'uuid' })
  recordedByUserId: string;

  @Column({ type: 'timestamptz' })
  ts: Date;

  @Column({ type: 'smallint' })
  systolic: number;

  @Column({ type: 'smallint' })
  diastolic: number;

  @Column({ type: 'smallint', nullable: true })
  pulse: number | null;

  @Column({ type: 'text', nullable: true })
  arm: string | null;

  @Column({ type: 'text', nullable: true })
  position: string | null;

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
