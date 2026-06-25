import {
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { BpReading } from './entities/bp-reading.entity';
import { Subject } from '../subjects/entities/subject.entity';
import { CreateBpReadingDto } from './dto/create-bp-reading.dto';

@Injectable()
export class BpService {
  constructor(
    @InjectRepository(BpReading)
    private readonly bpRepo: Repository<BpReading>,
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
    dto: CreateBpReadingDto,
  ): Promise<BpReading> {
    await this.assertSubjectOwnership(dto.subjectId, householdId);

    if (dto.syncId) {
      const existing = await this.bpRepo.findOne({
        where: { syncId: dto.syncId },
      });
      if (existing) return existing;
    }

    const reading = this.bpRepo.create({
      ...dto,
      ts: new Date(dto.ts),
      recordedByUserId: userId,
      source: dto.source ?? 'manual',
    });
    return this.bpRepo.save(reading);
  }

  async findForSubject(
    subjectId: string,
    householdId: string,
    limit = 50,
  ): Promise<BpReading[]> {
    await this.assertSubjectOwnership(subjectId, householdId);
    return this.bpRepo.find({
      where: { subjectId },
      order: { ts: 'DESC' },
      take: limit,
    });
  }
}
