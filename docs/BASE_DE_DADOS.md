# Smart Hospital — base de dados local

## Arranque no Windows

Instala o XAMPP, inicia MySQL no painel e confirma que a porta 3306 está livre. O ensaio usou MariaDB 10.4.32 e JDK 25. Define JAVA_HOME para a pasta do JDK 25 e abre PowerShell na raiz do repositório. O Wrapper descarrega Maven 3.9.11 na primeira execução.

```powershell
$env:Path = "C:\xampp\mysql\bin;$env:JAVA_HOME\bin;$env:Path"
mysql -h localhost -u root -p -e "CREATE DATABASE hospital_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; CREATE DATABASE hospital_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
$env:DB_USERNAME = 'root'
$env:DB_URL = 'jdbc:mysql://localhost:3306/hospital_dev'
$env:TEST_DB_URL = 'jdbc:mysql://localhost:3306/hospital_test'
# Apenas se existir palavra-passe local
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Senha MariaDB' -AsSecureString)).Password
Set-Location backend
.\mvnw.cmd -v
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Em XAMPP sem senha prime Enter no pedido do mysql e omite a linha DB_PASSWORD. Usa apenas uma sessão local de confiança. Se uma base já existir, verifica a origem e escolhe nomes novos para as duas bases, ajustando os URLs. Não atives perfis adicionais. O perfil antigo test usa H2 e é incompatível com estas migrações. Confirma que não há SPRING_DATASOURCE_URL nem SPRING_FLYWAY_URL a sobrepor os destinos. Os testes escrevem dados persistentes. Usa sempre uma base descartável separada.

O starter do Flyway inclui flyway-core. O módulo flyway-mysql suporta MariaDB. O Flyway aplica V1, V2 e V3 antes do Hibernate validar o esquema. Não importes SQL à mão. Se uma base tiver tabelas sem histórico, usa outra vazia. Mantém clean desativado e nunca alteres migrações aplicadas.

Noutro terminal com o cliente mysql no PATH, verifica ambas as bases substituindo o nome conforme necessário.

```powershell
mysql -u root -p hospital_dev -e "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;"
```

Espera três linhas com success igual a 1. Para repetir de raiz escolhe outro nome vazio e atualiza o URL correspondente. O backend expõe POST /login em http://localhost:8080 com campos JSON email e password. A V2 inclui ana.costa@paciente.teste e miguel.antunes@hospital.teste com a senha fictícia `Teste123!`. Não uses estes dados fora da demonstração local. O teste HTTP usa uma porta aleatória.

## Backup e restauro

A partir de backend, com mysql e mysqldump no PATH e a conta local root, escolhe um ficheiro novo fora do Git e sem espaços. DB_NAME seleciona a origem do backup (por omissão hospital). O script pede a senha. Em Bash usa backup.sh e restore.sh na mesma pasta com DB_HOST e DB_USER locais.

```powershell
Set-Location src/main/resources/db/scripts
$env:DB_NAME = 'hospital_dev'
.\backup.bat C:\xampp\tmp\hospital_dev_01.sql
```

Confirma que o ficheiro tem conteúdo. **O restauro elimina e recria o destino.** Verifica primeiro que o nome está livre no servidor local. Se a consulta devolver alguma linha, escolhe outro nome. Confirma o nome quando solicitado.

```powershell
mysql -u root -p -e "SHOW DATABASES LIKE 'hospital_restore_01';"
.\restore.bat C:\xampp\tmp\hospital_dev_01.sql hospital_restore_01
mysql -u root -p hospital_restore_01 -e "SELECT version, success FROM flyway_schema_history; SELECT COUNT(*) FROM utilizador;"
```

## Comparação JPA com V1

As 23 entidades usam a convenção snake_case do Boot. Os IDs são Long com IDENTITY nas raízes e PK partilhada nas subclasses JOINED. Os enums são STRING com valores limitados pelos CHECK da V1. As FKs e cascatas SQL continuam sob controlo das migrações. A validação Hibernate não verifica todos os CHECK, índices e limites de texto.

| Entidade | Tabela | Divergência ou confirmação |
|---|---|---|
| Utilizador | utilizador | JOINED mantido, password_hash, perfil e limites obrigatórios |
| Paciente | paciente | telefone, Morada embedded, NIF opcional único, processo inverso |
| ProfissionalSaude | profissional_saude | numero_cedula único obrigatório |
| Medico | medico | ManyToMany via medico_especialidade |
| Enfermeiro | enfermeiro | PK herdada compatível |
| Especialidade | especialidade | nome único de 100 |
| RegistoAcesso | registo_acesso | utilizador obrigatório, processo opcional, limites e data_hora |
| ProcessoClinico | processo_clinico | dono da FK paciente_id única, número único e data obrigatória |
| AtribuicaoClinica | atribuicao_clinica | profissional_id e processo obrigatórios, início obrigatório, fim opcional |
| HorarioTrabalho | horario_trabalho | DayOfWeek textual, duracao_consulta_min, horas e médico obrigatórios |
| Vaga | vaga | médico obrigatório, horário opcional, versao BIGINT com @Version, UNIQUE médico/início na V1 |
| Consulta | consulta | FKs obrigatórias, vaga_ocupada_id gerada sem mapping, especialidade na V3 |
| PedidoListaEspera | pedido_lista_espera | datas, paciente e estado obrigatórios, alvo validado por CHECK |
| NotaClinica | nota_clinica | TEXT, data, médico e processo obrigatórios |
| RevisaoNota | revisao_nota | texto_anterior TEXT, alterada_em e nota obrigatórios, médico na V3 |
| Diagnostico | diagnostico | codigo_cid de 10, descrição, data e FKs obrigatórias |
| Alergia | alergia | gravidade e FKs obrigatórias, observações até 500 |
| Substancia | substancia | nome único de 150 |
| Medicamento | medicamento | dose_max_diaria_mg, ManyToMany via medicamento_substancia |
| Prescricao | prescricao | emissão e validade opcionais, estado e FKs obrigatórios |
| LinhaPrescricao | linha_prescricao | duracao_dias, dose, posologia e FKs obrigatórias |
| AlertaClinico | alerta_clinico | prescrição obrigatória, justificado_por_id opcional, limites de texto |
| Notificacao | notificacao | utilizador obrigatório, tipos, tamanhos e criada_em |

A V3 preserva a especialidade escolhida numa consulta mesmo quando o médico tem várias. Guarda também quem reviu a nota, que pode diferir do autor original. Ambos os campos aceitam NULL para registos antigos. O cancelamento é gravado antes da substituição para libertar o índice uq_consulta_vaga_ativa dentro da transação.

As tabelas sessao (PK token VARCHAR 64), interacao, pedido_renovacao, requisicao_exame, resultado_exame, atestado, copia_seguranca e preferencia_notificacao não têm entidade nesta versão. As duas tabelas de ligação usam ManyToMany. RelatorioHistorico e eventos ficam fora da persistência.
