INSERT INTO meta_tenant(id, external_id, created_at, updated_at)
VALUES (100, 'f516636b-a59a-4877-8940-615d9e2ffe18', '2024-05-13 16:54:32.832606', '2024-05-13 16:54:32.832606');

INSERT INTO meta_account(id, tenant_id, business_account_id, channel, access_token, external_id, meta_app_id,
                         webhook_verify_token, app_id, created_at)
VALUES (1000, 100, 'businessAccountId', 'WHATSAPP', 'TheAcCeSsToKen', 'f516636b-a59a-4877-8940-615d9e2ffe18', '123321',
        'the_ token', 'appId', '2024-05-13 16:54:32.832606')