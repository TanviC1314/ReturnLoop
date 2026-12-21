-- Free-text note a reviewer can leave when recording a disposition
-- decision (see ReturnService.updateDisposition). Optional, so no
-- backfill is needed for existing rows.
ALTER TABLE returns ADD COLUMN review_notes TEXT;
