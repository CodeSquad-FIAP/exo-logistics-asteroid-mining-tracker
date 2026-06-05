using Microsoft.EntityFrameworkCore;
using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<TipoMinerio> TiposMinerio => Set<TipoMinerio>();
    public DbSet<Investidor> Investidores => Set<Investidor>();
    public DbSet<Missao> Missoes => Set<Missao>();
    public DbSet<Lote> Lotes => Set<Lote>();
    public DbSet<Telemetria> Telemetrias => Set<Telemetria>();
    public DbSet<Lance> Lances => Set<Lance>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        base.OnModelCreating(modelBuilder);

        modelBuilder.Entity<TipoMinerio>(entity =>
        {
            entity.ToTable("TIPO_MINERIO");
            entity.Property(e => e.Id).HasColumnName("ID_TIPO_MINERIO");
            entity.Property(e => e.Nome).HasColumnName("NOME").HasMaxLength(50).IsRequired();
            entity.Property(e => e.PrecoBaseKg).HasColumnName("PRECO_BASE_KG").IsRequired();
            entity.Property(e => e.Descricao).HasColumnName("DESCRICAO").HasMaxLength(500);
            entity.HasIndex(e => e.Nome).IsUnique();
        });

        modelBuilder.Entity<Investidor>(entity =>
        {
            entity.ToTable("INVESTIDOR");
            entity.Property(e => e.Id).HasColumnName("ID_INVESTIDOR");
            entity.Property(e => e.Nome).HasColumnName("NOME").HasMaxLength(200).IsRequired();
            entity.Property(e => e.Email).HasColumnName("EMAIL").HasMaxLength(200).IsRequired();
            entity.Property(e => e.SenhaHash).HasColumnName("SENHA_HASH").HasMaxLength(500).IsRequired();
            entity.Property(e => e.DtCadastro).HasColumnName("DT_CADASTRO");
            entity.HasIndex(e => e.Email).IsUnique();
        });

        modelBuilder.Entity<Missao>(entity =>
        {
            entity.ToTable("MISSAO");
            entity.Property(e => e.Id).HasColumnName("ID_MISSAO");
            entity.Property(e => e.Nome).HasColumnName("NOME").HasMaxLength(200).IsRequired();
            entity.Property(e => e.Origem).HasColumnName("ORIGEM").HasMaxLength(100).IsRequired();
            entity.Property(e => e.DtLancamento).HasColumnName("DT_LANCAMENTO").IsRequired();
            entity.Property(e => e.DtChegadaEstimada).HasColumnName("DT_CHEGADA_ESTIMADA").IsRequired();
            entity.Property(e => e.StatusMissao).HasColumnName("STATUS_MISSAO").HasMaxLength(30).HasDefaultValue("ATIVA");
        });

        modelBuilder.Entity<Lote>(entity =>
        {
            entity.ToTable("LOTE");
            entity.Property(e => e.Id).HasColumnName("ID_LOTE");
            entity.Property(e => e.IdMissao).HasColumnName("ID_MISSAO").IsRequired();
            entity.Property(e => e.IdTipoMinerio).HasColumnName("ID_TIPO_MINERIO").IsRequired();
            entity.Property(e => e.IdInvestidor).HasColumnName("ID_INVESTIDOR");
            entity.Property(e => e.PesoKg).HasColumnName("PESO_KG").IsRequired();
            entity.Property(e => e.PrecoTotal).HasColumnName("PRECO_TOTAL").IsRequired();
            entity.Property(e => e.StatusLote).HasColumnName("STATUS_LOTE").HasMaxLength(20).HasDefaultValue("DISPONIVEL");
            entity.Property(e => e.DtCompra).HasColumnName("DT_COMPRA");

            entity.HasOne(e => e.Missao).WithMany(m => m.Lotes).HasForeignKey(e => e.IdMissao);
            entity.HasOne(e => e.TipoMinerio).WithMany().HasForeignKey(e => e.IdTipoMinerio);
            entity.HasOne(e => e.Investidor).WithMany(i => i.Lotes).HasForeignKey(e => e.IdInvestidor);
        });

        modelBuilder.Entity<Telemetria>(entity =>
        {
            entity.ToTable("TELEMETRIA");
            entity.Property(e => e.Id).HasColumnName("ID_TELEMETRIA");
            entity.Property(e => e.IdLote).HasColumnName("ID_LOTE").IsRequired();
            entity.Property(e => e.TemperaturaCelsius).HasColumnName("TEMPERATURA_CELSIUS");
            entity.Property(e => e.IntegridadeEstruturalPct).HasColumnName("INTEGRIDADE_ESTRUTURAL_PCT");
            entity.Property(e => e.AltitudeKm).HasColumnName("ALTITUDE_KM");
            entity.Property(e => e.StatusSensor).HasColumnName("STATUS_SENSOR").HasMaxLength(20);
            entity.Property(e => e.DtLeitura).HasColumnName("DT_LEITURA");

            entity.HasOne(e => e.Lote).WithMany(l => l.Telemetrias).HasForeignKey(e => e.IdLote);
        });

        modelBuilder.Entity<Lance>(entity =>
        {
            entity.ToTable("LANCE");
            entity.Property(e => e.Id).HasColumnName("ID_LANCE");
            entity.Property(e => e.IdLote).HasColumnName("ID_LOTE").IsRequired();
            entity.Property(e => e.IdInvestidor).HasColumnName("ID_INVESTIDOR").IsRequired();
            entity.Property(e => e.Valor).HasColumnName("VALOR").IsRequired();
            entity.Property(e => e.DtLance).HasColumnName("DT_LANCE");

            entity.HasOne(e => e.Lote).WithMany(l => l.Lances).HasForeignKey(e => e.IdLote);
            entity.HasOne(e => e.Investidor).WithMany().HasForeignKey(e => e.IdInvestidor);
            entity.HasIndex(e => new { e.IdLote, e.Valor }).IsDescending(false, true);
        });
    }
}
