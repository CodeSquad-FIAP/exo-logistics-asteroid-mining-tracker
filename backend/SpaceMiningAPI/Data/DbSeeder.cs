using SpaceMiningAPI.Models;

namespace SpaceMiningAPI.Data;

public static class DbSeeder
{
    public static void Seed(AppDbContext db)
    {
        if (db.TiposMinerio.Any()) return; // ja populado

        // Investidores (precisa ser antes dos lances)
        var helena = new Investidor { Nome = "Helena Torres", Email = "helena.torres@email.com", SenhaHash = "seed_only" };
        var ricardo = new Investidor { Nome = "Ricardo Oliveira", Email = "ricardo.oliveira@email.com", SenhaHash = "seed_only" };
        var spaceVentures = new Investidor { Nome = "Space Ventures Corp", Email = "contato@spaceventures.com", SenhaHash = "seed_only" };
        db.Investidores.AddRange(helena, ricardo, spaceVentures);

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
        var lote1 = new Lote { IdMissao = missao1.Id, IdTipoMinerio = platina.Id, PesoKg = 50.00m, PrecoTotal = 1425000.00m, StatusLote = "EM_TRANSITO" };
        var lote2 = new Lote { IdMissao = missao2.Id, IdTipoMinerio = helio3.Id, PesoKg = 200.00m, PrecoTotal = 240000.00m, StatusLote = "EM_LEILAO" };
        var lote3 = new Lote { IdMissao = missao3.Id, IdTipoMinerio = titanio.Id, PesoKg = 500.00m, PrecoTotal = 225000.00m, StatusLote = "ENTREGUE" };
        var lote4 = new Lote { IdMissao = missao2.Id, IdTipoMinerio = platina.Id, PesoKg = 100.00m, PrecoTotal = 3100000.00m, StatusLote = "EM_LEILAO" };
        db.Lotes.AddRange(lote1, lote2, lote3, lote4);

        db.SaveChanges();

        // Lances para lotes em leilao (agora os investidores existem no banco)
        db.Lances.AddRange(
            new Lance { IdLote = lote2.Id, IdInvestidor = helena.Id, Valor = 250000.00m, DtLance = DateTime.UtcNow.AddHours(-2) },
            new Lance { IdLote = lote2.Id, IdInvestidor = ricardo.Id, Valor = 260000.00m, DtLance = DateTime.UtcNow.AddHours(-1) },
            new Lance { IdLote = lote2.Id, IdInvestidor = spaceVentures.Id, Valor = 275000.00m, DtLance = DateTime.UtcNow.AddMinutes(-30) },
            new Lance { IdLote = lote4.Id, IdInvestidor = spaceVentures.Id, Valor = 3200000.00m, DtLance = DateTime.UtcNow.AddHours(-3) },
            new Lance { IdLote = lote4.Id, IdInvestidor = helena.Id, Valor = 3350000.00m, DtLance = DateTime.UtcNow.AddMinutes(-45) }
        );

        db.SaveChanges();
    }
}
