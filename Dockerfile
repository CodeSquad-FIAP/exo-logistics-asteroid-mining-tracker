# Dockerfile — Space Mining API
# Global Solution 2026/1 — FIAP

FROM mcr.microsoft.com/dotnet/sdk:6.0 AS build
WORKDIR /app

# Restore
COPY backend/SpaceMiningAPI/*.csproj ./backend/SpaceMiningAPI/
WORKDIR /app/backend/SpaceMiningAPI
RUN dotnet restore

# Build
COPY . .
WORKDIR /app/backend/SpaceMiningAPI
RUN dotnet publish -c Release -o /app/publish

# Runtime
FROM mcr.microsoft.com/dotnet/aspnet:6.0 AS runtime
WORKDIR /app
COPY --from=build /app/publish .
EXPOSE 5198
ENV ASPNETCORE_URLS=http://+:5198
ENTRYPOINT ["dotnet", "SpaceMiningAPI.dll"]
