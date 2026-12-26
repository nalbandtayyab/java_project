import type { ReactNode } from 'react';
import { SortArrowIcon } from './Icons';

export interface TableColumn<T> {
  key: string;
  label: string;
  sortKey?: string;
  align?: 'left' | 'right';
  mono?: boolean;
  render: (row: T) => ReactNode;
}

interface TableProps<T> {
  columns: ReadonlyArray<TableColumn<T>>;
  rows: ReadonlyArray<T>;
  getRowKey: (row: T) => string | number;
  sort?: string;
  dir?: 'asc' | 'desc';
  onSort?: (sortKey: string) => void;
  className?: string;
}

export function Table<T>({
  columns,
  rows,
  getRowKey,
  sort,
  dir = 'asc',
  onSort,
  className = '',
}: TableProps<T>) {
  return (
    <div className={`w-full overflow-x-auto ${className}`}>
      <table className="ledger-table w-full border-collapse text-base">
        <thead className="sticky top-0 bg-bg z-10">
          <tr className="border-b border-rule-strong">
            {columns.map((col) => {
              const isSortable = Boolean(col.sortKey && onSort);
              const isActive = Boolean(col.sortKey && sort === col.sortKey);
              const ariaSort = isActive ? (dir === 'asc' ? 'ascending' : 'descending') : 'none';
              return (
                <th
                  key={col.key}
                  scope="col"
                  aria-sort={isSortable ? ariaSort : undefined}
                  className={`h-9 px-3 label-caps font-normal whitespace-nowrap ${
                    col.align === 'right' ? 'text-right' : 'text-left'
                  }`}
                >
                  {isSortable && col.sortKey ? (
                    <button
                      type="button"
                      onClick={() => onSort?.(col.sortKey as string)}
                      className={`inline-flex items-center gap-1 uppercase tracking-[0.08em] transition-colors ${
                        isActive ? 'text-ink' : 'text-ink-muted hover:text-ink'
                      }`}
                    >
                      <span>{col.label}</span>
                      {isActive ? <SortArrowIcon direction={dir} className="w-3 h-3 text-cyan" /> : null}
                    </button>
                  ) : (
                    col.label
                  )}
                </th>
              );
            })}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr
              key={getRowKey(row)}
              className="border-b border-rule hover:bg-surface-hover transition-colors"
            >
              {columns.map((col) => (
                <td
                  key={col.key}
                  data-label={col.label}
                  className={`h-10 px-3 text-ink-secondary ${
                    col.align === 'right' ? 'text-right' : 'text-left'
                  } ${col.mono ? 'font-mono text-xs tabular-nums' : ''}`}
                >
                  {col.render(row)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
