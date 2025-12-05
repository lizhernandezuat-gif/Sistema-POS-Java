USE master;
GO

-- Habilitar usuario SA
ALTER LOGIN sa ENABLE;
GO

-- Cambiar contraseña de SA
ALTER LOGIN sa WITH PASSWORD = 'Admin123456';
GO

-- Habilitar autenticación mixta (SQL Server + Windows)
EXEC xp_instance_regwrite 
    N'HKEY_LOCAL_MACHINE', 
    N'Software\Microsoft\MSSQLServer\MSSQLServer',
    N'LoginMode', 
    REG_DWORD, 
    2;
GO

PRINT '╔════════════════════════════════════════╗';
PRINT '║    ✅ USUARIO SA CONFIGURADO ✅       ║';
PRINT '╚════════════════════════════════════════╝';
PRINT '';
PRINT 'Usuario: sa';
PRINT 'Contraseña: Admin123456';
PRINT '';
PRINT '⚠️ IMPORTANTE: Reinicia SQL Server desde services.msc';
GO