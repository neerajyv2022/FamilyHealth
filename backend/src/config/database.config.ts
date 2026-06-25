import { DataSource, DataSourceOptions } from 'typeorm';

export const dataSourceOptions: DataSourceOptions = {
  type: 'postgres',
  url: process.env.DATABASE_URL,
  // Entities are loaded by NestJS autoLoadEntities; this DataSource is for migration CLI only
  entities: ['src/**/*.entity.ts'],
  migrations: ['src/migrations/*.ts'],
  migrationsTableName: 'typeorm_migrations',
};

// Default export is required by the TypeORM CLI (migration:run, migration:revert)
export default new DataSource(dataSourceOptions);
