using System.Text.Json.Serialization;
using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.Middleware;
using SpaceMiningAPI.Repositories;
using SpaceMiningAPI.Services;

var builder = WebApplication.CreateBuilder(args);

// ── Database ──
// Priority: ORACLE_CONN_STRING env → ConnectionStrings:OracleConnection in config → SQLite fallback
var oracleConn = Environment.GetEnvironmentVariable("ORACLE_CONN_STRING")
                 ?? builder.Configuration.GetConnectionString("OracleConnection");

if (!string.IsNullOrEmpty(oracleConn))
{
    builder.Services.AddDbContext<AppDbContext>(options =>
        options.UseOracle(oracleConn, opts =>
            opts.MigrationsHistoryTable("__EFMigrationsHistory", "SYSTEM")));
}
else
{
    // Fallback: SQLite em memória para desenvolvimento
    builder.Services.AddDbContext<AppDbContext>(options =>
        options.UseSqlite("Data Source=spacedb_dev.sqlite"));
}

// ── Repositories ──
builder.Services.AddScoped<ILoteRepository, LoteRepository>();
builder.Services.AddScoped<IInvestidorRepository, InvestidorRepository>();
builder.Services.AddScoped<ITelemetriaRepository, TelemetriaRepository>();
builder.Services.AddScoped<ILanceRepository, LanceRepository>();

// ── Services ──
builder.Services.AddScoped<ILoteService, LoteService>();
builder.Services.AddScoped<IAuthService, AuthService>();
builder.Services.AddScoped<ITelemetriaService, TelemetriaService>();
builder.Services.AddScoped<ILanceService, LanceService>();

// ── Controllers + JSON ──
builder.Services.AddControllers()
    .AddJsonOptions(opts =>
    {
        opts.JsonSerializerOptions.ReferenceHandler = ReferenceHandler.IgnoreCycles;
        opts.JsonSerializerOptions.PropertyNamingPolicy = System.Text.Json.JsonNamingPolicy.CamelCase;
    });

// ── Swagger ──
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(c =>
{
    c.SwaggerDoc("v1", new()
    {
        Title = "Space Mining API",
        Description = "API da plataforma de mineracao e leilao espacial — Global Solution 2026/1 FIAP",
        Version = "v1"
    });
});

var app = builder.Build();

// ── Seed SQLite in-memory ──
if (string.IsNullOrEmpty(oracleConn))
{
    using var scope = app.Services.CreateScope();
    var db = scope.ServiceProvider.GetRequiredService<AppDbContext>();
    db.Database.EnsureCreated();
    DbSeeder.Seed(db);
}

// ── Middleware ──
app.UseMiddleware<ErrorHandlingMiddleware>();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.MapControllers();

app.Run();
