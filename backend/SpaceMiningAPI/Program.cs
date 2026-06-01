using System.Text.Json.Serialization;
using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Data;
using SpaceMiningAPI.Middleware;
using SpaceMiningAPI.Repositories;
using SpaceMiningAPI.Services;

var builder = WebApplication.CreateBuilder(args);

// ── Oracle Database ──
var connString = Environment.GetEnvironmentVariable("ORACLE_CONN_STRING")
                 ?? builder.Configuration.GetConnectionString("OracleConnection")
                 ?? throw new InvalidOperationException("Defina ORACLE_CONN_STRING: a connection string nao e versionada.");

builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseOracle(connString, opts =>
        opts.MigrationsHistoryTable("__EFMigrationsHistory", "SYSTEM")));

// ── Repositories ──
builder.Services.AddScoped<ILoteRepository, LoteRepository>();
builder.Services.AddScoped<IInvestidorRepository, InvestidorRepository>();
builder.Services.AddScoped<ITelemetriaRepository, TelemetriaRepository>();

// ── Services ──
builder.Services.AddScoped<ILoteService, LoteService>();
builder.Services.AddScoped<IAuthService, AuthService>();
builder.Services.AddScoped<ITelemetriaService, TelemetriaService>();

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
        Description = "API da plataforma de mineração e leilão espacial — Global Solution 2026/1 FIAP",
        Version = "v1"
    });
});

var app = builder.Build();

// ── Middleware ──
app.UseMiddleware<ErrorHandlingMiddleware>();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.MapControllers();

app.Run();
