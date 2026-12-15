INSERT INTO demo_secrets (id, label, payload)
SELECT 1, 'welcome', 'demo-payload'
WHERE NOT EXISTS (SELECT 1 FROM demo_secrets WHERE id = 1);

INSERT INTO vault_entries (id, owner_user, title, ciphertext)
SELECT 101, 'user-100', 'payroll-draft', 'c2VjcmV0LWRlbW8tMTAw'
WHERE NOT EXISTS (SELECT 1 FROM vault_entries WHERE id = 101);

INSERT INTO vault_entries (id, owner_user, title, ciphertext)
SELECT 202, 'user-200', 'acquisition-term-sheet', 'c2VjcmV0LWRlbW8tMjAw'
WHERE NOT EXISTS (SELECT 1 FROM vault_entries WHERE id = 202);

INSERT INTO vault_shares (id, entry_id, grantee, active, expires_at)
SELECT 1, 202, 'user-100', TRUE, TIMESTAMP '2027-03-01 00:00:00'
WHERE NOT EXISTS (SELECT 1 FROM vault_shares WHERE id = 1);