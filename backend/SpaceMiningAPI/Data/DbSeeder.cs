using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Data;

public static class DbSeeder
{
    public static void Seed(AppDbContext db)
    {
        if (db.TiposMinerio.Any()) return; // ja populado

        // Tipos de Minerio
        var platina = new TipoMinerio { Nome = "Platina", PrecoBaseKg = 28500.00m, Descricao = "Metal precioso de alta densidade" };
        var helio3 = new TipoMinerio { Nome = "Helio-3", PrecoBaseKg = 1200.00m, Descricao = "Isotopo raro na Terra, abundante na Lua" };
        var titanio = new TipoMinerio { Nome = "Titanio", PrecoBaseKg = 450.00m, Descricao = "Metal leve e resistente a corrosao" };
        db.TiposMinerio.AddRange(platina, helio3, titanio);

        // Missoes
        var missao1 = new Missao { Nome = "Artemis Cargo III", Origem = "Lua — Mare Imbrium", DtLancamento = new DateTime(2026, 2, 10), DtChegadaEstimada = new DateTime(2026, 6, 15), StatusMissao = "ATIVA" };
        var missao2 = new Missao { Nome = "Luna Mining Alpha", Origem = "Lua — Oceanus Procellarum", DtLancamento = new DateTime(2026, 1, 20), DtChegadaEstimada = new DateTime(2026, 5, 30), StatusMissao = "CONCLUIDA" };
        var missao3 = new Missao { Nome = "Asteroid Belt Beta", Origem = "Asteroide 16 Psyche", DtLancamento = new DateTime(2025, 11, 5), DtChegadaEstimada = new DateTime(2026, 8, 20), StatusMissao = "ATIVA" };
        db.Missoes.AddRange(missao1, missao2, missao3);

        db.SaveChanges();

        // Lotes
        db.Lotes.AddRange(
            new Lote { IdMissao = missao1.Id, IdTipoMinerio = platina.Id, PesoKg = 50.00m, PrecoTotal = 1425000.00m, StatusLote = "EM_TRANSITO" },
            new Lote { IdMissao = missao2.Id, IdTipoMinerio = helio3.Id, PesoKg = 200.00m, PrecoTotal = 240000.00m, StatusLote = "DISPONIVEL" },
            new Lote { IdMissao = missao3.Id, IdTipoMinerio = titanio.Id, PesoKg = 500.00m, PrecoTotal = 225000.00m, StatusLote = "ENTREGUE" }
        );

        db.SaveChanges();
    }
}
