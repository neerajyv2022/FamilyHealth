import {
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { IsNull, Repository } from 'typeorm';
import { Subject } from './entities/subject.entity';
import { CreateSubjectDto } from './dto/create-subject.dto';
import { UpdateSubjectDto } from './dto/update-subject.dto';

@Injectable()
export class SubjectsService {
  constructor(
    @InjectRepository(Subject) private readonly repo: Repository<Subject>,
  ) {}

  async findAll(householdId: string): Promise<Subject[]> {
    return this.repo.find({
      where: { householdId, archivedAt: IsNull() },
      order: { createdAt: 'ASC' },
    });
  }

  async findOne(id: string, householdId: string): Promise<Subject> {
    const subject = await this.repo.findOne({ where: { id } });
    if (!subject) throw new NotFoundException();
    if (subject.householdId !== householdId) throw new ForbiddenException();
    return subject;
  }

  async create(householdId: string, dto: CreateSubjectDto): Promise<Subject> {
    const subject = this.repo.create({ ...dto, householdId });
    return this.repo.save(subject);
  }

  async update(
    id: string,
    householdId: string,
    dto: UpdateSubjectDto,
  ): Promise<Subject> {
    const subject = await this.findOne(id, householdId);
    Object.assign(subject, dto);
    return this.repo.save(subject);
  }

  async archive(id: string, householdId: string): Promise<void> {
    const subject = await this.findOne(id, householdId);
    subject.archivedAt = new Date();
    await this.repo.save(subject);
  }
}
