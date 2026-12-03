-- Required for the no-login Admin APK to read submissions.
-- WARNING: this allows anyone with the app's public API endpoint/key to read
-- every row in public.submissions. Do not store passwords, OTPs, bank PINs,
-- or other secrets in this table.

ALTER TABLE public.submissions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Allow admin app to read submissions"
ON public.submissions;

CREATE POLICY "Allow admin app to read submissions"
ON public.submissions
FOR SELECT
TO anon, authenticated
USING (true);
