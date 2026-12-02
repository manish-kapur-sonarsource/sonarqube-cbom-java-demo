INSERT INTO demo_secrets (id, label, payload)
SELECT 1, 'welcome', 'demo-payload'
WHERE NOT EXISTS (SELECT 1 FROM demo_secrets WHERE id = 1);

INSERT INTO vault_entries (id, owner_user, title, ciphertext)
SELECT 101, 'user-100', 'payroll-draft', 'c2VjcmV0LWRlbW8tMTAw'
WHERE NOT EXISTS (SELECT 1 FROM vault_entries WHERE id = 101);

INSERT INTO vault_entries (id, owner_user, title, ciphertext)
SELECT 202, 'user-200', 'acquisition-term-sheet', 'c2VjcmV0LWRlbW8tMjAw'
WHERE NOT EXISTS (SELECT 1 FROM vault_entries WHERE id = 202);