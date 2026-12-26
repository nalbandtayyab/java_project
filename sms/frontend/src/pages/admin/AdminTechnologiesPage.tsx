import { useRef } from 'react';
import { Link } from 'react-router-dom';
import { usePageMeta } from '@/utils/usePageMeta';

interface TechEntry {
  name: string;
  version: string;
  role: string;
  location: string;
}

interface TechGroup {
  title: string;
  items: TechEntry[];
}

const TECH_GROUPS: TechGroup[] = [
  {
    title: 'Backend',
    items: [
      {
        name: 'Java',
        version: '17',
        role: 'Primary backend language (maven.compiler.release)',
        location: 'backend/src/main/java/com/sms/',
      },
      {
        name: 'Spring Core & Web MVC',
        version: '6.2.19',
        role: 'IoC container, constructor DI, REST controllers, CSRF interceptor, advice',
        location: 'config/, web/, service/',
      },
      {
        name: 'Jakarta Servlet API',
        version: '6.0.0',
        role: 'Login, logout, and health servlets; filters; HttpSession cookie auth',
        location: 'servlet/, filter/, security/',
      },
      {
        name: 'Jackson + JSR-310',
        version: '2.18.2',
        role: 'JSON serialization and ISO java.time formatting',
        location: 'config/WebConfig.java, web/dto/',
      },
      {
        name: 'Jakarta Bean Validation',
        version: '3.0.2',
        role: 'Request DTO validation annotations',
        location: 'web/dto/',
      },
      {
        name: 'Hibernate Validator',
        version: '8.0.6.Final',
        role: 'Bean Validation reference engine (no Hibernate ORM / JPA)',
        location: 'backend/pom.xml',
      },
      {
        name: 'jBCrypt',
        version: '0.4',
        role: 'Adaptive BCrypt password hashing and verification',
        location: 'util/PasswordUtil.java',
      },
      {
        name: 'Logback Classic',
        version: '1.6.10',
        role: 'Structured SLF4J logging with requestId MDC correlation',
        location: 'backend/src/main/resources/',
      },
      {
        name: 'Swagger Core (OpenAPI 3)',
        version: '2.2.56',
        role: 'OpenAPI JSON spec generation (pure Jakarta, no bundled UI)',
        location: 'web/controller/OpenApiController.java',
      },
    ],
  },
  {
    title: 'Database & Migrations',
    items: [
      {
        name: 'MySQL Connector/J',
        version: '9.2.0',
        role: 'Plain JDBC driver with PreparedStatement queries only',
        location: 'dao/*Impl.java',
      },
      {
        name: 'HikariCP',
        version: '7.1.0',
        role: 'JDBC connection pooling configured from environment variables',
        location: 'config/AppConfig.java',
      },
      {
        name: 'Flyway (Core & MySQL)',
        version: '11.3.4',
        role: 'Versioned schema and dev-only sample data migrations (V1–V6)',
        location: 'backend/src/main/resources/db/',
      },
    ],
  },
  {
    title: 'Frontend',
    items: [
      {
        name: 'React & React DOM',
        version: '^18.3.1',
        role: 'Component-based SPA UI library',
        location: 'frontend/src/',
      },
      {
        name: 'TypeScript',
        version: '^5.7.3',
        role: 'Static typing across API DTOs, forms, and UI components',
        location: 'frontend/src/',
      },
      {
        name: 'Vite',
        version: '^6.0.11',
        role: 'Dev server with /api proxy, bundling, and route code splitting',
        location: 'frontend/vite.config.ts',
      },
      {
        name: 'React Router DOM',
        version: '^6.28.2',
        role: 'Client-side routing and role-guarded route trees',
        location: 'frontend/src/app/router.tsx',
      },
      {
        name: 'TanStack Query',
        version: '^5.66.0',
        role: 'Server-state caching, pagination, mutations, and refetching',
        location: 'frontend/src/api/hooks.ts',
      },
      {
        name: 'Axios',
        version: '^1.7.9',
        role: 'Credentialed HTTP client with automatic CSRF header injection',
        location: 'frontend/src/api/client.ts',
      },
      {
        name: 'React Hook Form + Zod',
        version: '^7.54.2 / ^3.24.1',
        role: 'Schema-validated forms matching backend rules',
        location: 'frontend/src/validation/, pages/',
      },
      {
        name: 'Tailwind CSS',
        version: '^3.4.17',
        role: 'Utility styling mapped to CSS custom property design tokens',
        location: 'frontend/tailwind.config.js, src/styles/tokens.css',
      },
      {
        name: 'Self-hosted Fontsource Fonts',
        version: '^5.3.1',
        role: 'Instrument Serif, Geist Sans, and Geist Mono (no CDN)',
        location: 'frontend/package.json',
      },
    ],
  },
  {
    title: 'Testing & Build',
    items: [
      {
        name: 'JUnit Jupiter',
        version: '5.14.5',
        role: 'Backend unit and integration testing',
        location: 'backend/pom.xml (test scope)',
      },
      {
        name: 'Spring Test & Expressly',
        version: '6.2.19 / 5.0.0',
        role: 'Spring MVC test support and Jakarta EL for Bean Validation',
        location: 'backend/pom.xml (test scope)',
      },
      {
        name: 'Testcontainers (MySQL)',
        version: '1.20.4',
        role: 'Containerized MySQL integration test dependency',
        location: 'backend/pom.xml (test scope)',
      },
      {
        name: 'Vitest + Testing Library',
        version: '^2.1.8 / ^16.2.0',
        role: 'Frontend unit and component test runner with jsdom',
        location: 'frontend/package.json (devDependencies)',
      },
    ],
  },
];

export function AdminTechnologiesPage() {
  const headingRef = useRef<HTMLHeadingElement>(null);
  usePageMeta('Technologies Used', headingRef);

  return (
    <div className="space-y-10">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="label-caps mb-2">Admin</p>
          <h1
            ref={headingRef}
            tabIndex={-1}
            className="font-display text-display text-ink focus:outline-none"
          >
            Technologies used
          </h1>
          <p className="mt-2 text-base text-ink-secondary max-w-xl">
            Libraries, versions from the manifests, and where each piece lives in the repository.
          </p>
        </div>
        <Link to="/admin" className="text-xs text-ink-secondary hover:text-ink underline">
          Back to dashboard
        </Link>
      </div>

      <div className="space-y-10">
        {TECH_GROUPS.map((group) => (
          <section key={group.title} aria-label={group.title}>
            <h2 className="label-caps pb-2 border-b border-rule-strong">{group.title}</h2>
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left">
                <thead>
                  <tr className="border-b border-rule text-xs text-ink-muted">
                    <th className="py-2.5 pr-4 font-normal">Technology</th>
                    <th className="py-2.5 pr-4 font-normal">Version</th>
                    <th className="py-2.5 pr-4 font-normal">Role</th>
                    <th className="py-2.5 font-normal">Location</th>
                  </tr>
                </thead>
                <tbody>
                  {group.items.map((item) => (
                    <tr
                      key={item.name}
                      className="border-b border-rule hover:bg-surface transition-colors text-xs"
                    >
                      <td className="py-2.5 pr-4 text-ink font-medium whitespace-nowrap">
                        {item.name}
                      </td>
                      <td className="py-2.5 pr-4 font-mono text-ink-secondary tabular-nums whitespace-nowrap">
                        {item.version}
                      </td>
                      <td className="py-2.5 pr-4 text-ink-secondary">{item.role}</td>
                      <td className="py-2.5 font-mono text-ink-muted whitespace-nowrap">
                        {item.location}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        ))}
      </div>
    </div>
  );
}

export default AdminTechnologiesPage;
