import { DataSource, DataSourceOptions } from 'typeorm';

// When compiled to JS (production), paths resolve from dist/; in ts-node dev they stay at src/
const isCompiled = __filename.endsWith('.js');

export const dataSourceOptions: DataSourceOptions = {
  type: 'postgres',
  url: process.env.DATABASE_URL,
  // Entities are loaded by NestJS autoLoadEntities; this DataSource is for migration CLI only
  entities: isCompiled ? ['dist/**/*.entity.js'] : ['src/**/*.entity.ts'],
  migrations: isCompiled ? ['dist/migrations/*.js'] : ['src/migrations/*.ts'],
  migrationsTableName: 'typeorm_migrations',
};

// Default export is required by the TypeORM CLI (migration:run, migration:revert)
export default new DataSource(dataSourceOptions);
