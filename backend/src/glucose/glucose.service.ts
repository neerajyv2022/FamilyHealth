import {
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { GlucoseReading } from './entities/glucose-reading.entity';
import { Subject } from '../subjects/entities/subject.entity';
import { CreateGlucoseReadingDto } from './dto/create-glucose-reading.dto';

@Injectable()
export class GlucoseService {
  constructor(
    @InjectRepository(GlucoseReading)
    private readonly glucoseRepo: Repository<GlucoseReading>,
    @InjectRepository(Subject)
    private readonly subjectRepo: Repository<Subject>,
  ) {}

  private async assertSubjectOwnership(
    subjectId: string,
    householdId: string,
  ): Promise<void> {
    const subject = await this.subjectRepo.findOne({
      where: { id: subjectId },
    });
    if (!subject) throw new NotFoundException('Subject not found');
    if (subject.householdId !== householdId) throw new ForbiddenException();
  }

  async create(
    householdId: string,
    userId: string,
    dto: CreateGlucoseReadingDto,
  ): Promise<GlucoseReading> {
    await this.assertSubjectOwnership(dto.subjectId, householdId);

    if (dto.syncId) {
      const existing = await this.glucoseRepo.findOne({
        where: { syncId: dto.syncId },
      });
      if (existing) return existing;
    }

    const reading = this.glucoseRepo.create({
      subjectId: dto.subjectId,
      ts: new Date(dto.ts),
      valueMgdl: dto.valueMgdl,
      mealContext: dto.mealContext as GlucoseReading['mealContext'],
      source: dto.source ?? 'manual',
      photoUrl: dto.photoUrl ?? null,
      note: dto.note ?? null,
      syncId: dto.syncId ?? null,
      recordedByUserId: userId,
    });
    return this.glucoseRepo.save(reading);
  }

  async findForSubject(
    subjectId: string,
    householdId: string,
    limit = 50,
  ): Promise<GlucoseReading[]> {
    await this.assertSubjectOwnership(subjectId, householdId);
    return this.glucoseRepo.find({
      where: { subjectId },
      order: { ts: 'DESC' },
      take: limit,
    });
  }
}
