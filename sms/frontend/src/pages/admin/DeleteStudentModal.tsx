import { useRef } from 'react';
import { Button, Modal } from '@/components/ui';

interface DeleteStudentModalProps {
  open: boolean;
  studentName: string;
  studentId: number;
  loading: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}

export function DeleteStudentModal({
  open,
  studentName,
  studentId,
  loading,
  onCancel,
  onConfirm,
}: DeleteStudentModalProps) {
  const cancelRef = useRef<HTMLButtonElement>(null);

  return (
    <Modal
      open={open}
      onClose={onCancel}
      title="Delete student"
      description={`Delete ${studentName} (ID ${studentId})? This cannot be undone.`}
      footer={
        <>
          <Button ref={cancelRef} variant="secondary" onClick={onCancel} disabled={loading}>
            Cancel
          </Button>
          <Button variant="danger" onClick={onConfirm} loading={loading}>
            Delete student
          </Button>
        </>
      }
    >
      <p className="text-xs text-ink-muted">
        The record and its login access will be removed permanently. An audit entry will be saved.
      </p>
    </Modal>
  );
}
