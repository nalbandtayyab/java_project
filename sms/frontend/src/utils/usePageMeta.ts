import { useEffect, type RefObject } from 'react';

export function usePageMeta(title: string, headingRef?: RefObject<HTMLElement | null>) {
  useEffect(() => {
    document.title = `${title} · Student Ledger`;
    if (headingRef?.current) {
      headingRef.current.focus();
    }
  }, [title, headingRef]);
}
