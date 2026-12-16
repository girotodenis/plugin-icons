# plugin-icons

Plugin **Icons** (`icons-plugin`) do NexusMod — reúne temas de ícones públicos
(SVG) em variantes para tema **dark** e **light**, publicável de forma
independente via **GitHub Pages**.

- Repositório: https://github.com/girotodenis/plugin-icons
- Página do plugin (GitHub Pages): https://girotodenis.github.io/plugin-icons/
- JAR publicado: `https://girotodenis.github.io/plugin-icons/releases/icons-plugin-<versao>.jar`

## Temas incluídos

| Tema | Conjunto | Modo | Cor dos ícones | Licença |
| --- | --- | --- | --- | --- |
| `lucide-dark` | [Lucide](https://github.com/lucide-icons/lucide) | dark | `#F0F6FC` | ISC |
| `lucide-light` | [Lucide](https://github.com/lucide-icons/lucide) | light | `#1F2328` | ISC |
| `tabler-dark` | [Tabler Icons](https://github.com/tabler/tabler-icons) | dark | `#F0F6FC` | MIT |
| `tabler-light` | [Tabler Icons](https://github.com/tabler/tabler-icons) | light | `#1F2328` | MIT |
| `bootstrap-dark` | [Bootstrap Icons](https://github.com/twbs/icons) | dark | `#F0F6FC` | MIT |
| `bootstrap-light` | [Bootstrap Icons](https://github.com/twbs/icons) | light | `#1F2328` | MIT |

Cada tema contém o mesmo conjunto de 54 ícones comuns. Os arquivos ficam em
`src/main/resources/icons/<conjunto>/<modo>/<icone>.svg` e o catálogo em
`src/main/resources/icons/catalog.properties`.

As licenças dos conjuntos estão em
`src/main/resources/META-INF/licenses/` e são embarcadas no JAR.

## API para outros plugins

O JAR expõe o catálogo de ícones via
`com.dsg.nexusmod.icons.IconCatalog`:

```java
IconCatalog catalog = IconCatalog.load();
for (IconCatalog.Theme theme : catalog.themes()) {
    for (String iconId : theme.icons()) {
        URL svg = theme.iconUrl(iconId);
    }
}
```

Plugins que dependem de `icons-plugin` também acessam os recursos pelo próprio
classloader (o PF4J delega recursos para as dependências):

```java
getClass().getResourceAsStream("/icons/catalog.properties");
getClass().getResourceAsStream("/icons/lucide/dark/home.svg");
```

Declare a dependência no `plugin.properties` do plugin consumidor:

```properties
plugin.dependencies=icons-plugin@>=1.0.0
```

## Requisitos

- **Java 25+**
- **Maven 3.9+**
- Acesso à API base do NexusMod (`nexusmod-api` versão `1.0.0`) no repositório
  Maven local. Na primeira vez (ou após mudanças na base):

```bash
git clone https://github.com/girotodenis/NexusMod.git
cd NexusMod
mvn -B -pl nexusmod-api -am install -DskipTests
```

## Compilar localmente

```bash
mvn -B test package
```

O JAR é gerado em `target/plugin-icons-<versao>.jar`.

## Configurar o GitHub Pages (uma vez)

1. Crie o repositório `girotodenis/plugin-icons` e envie a branch `main`.
2. Em **Settings → Pages**, selecione **Source: GitHub Actions**.
3. Não é necessário escolher branch/pasta: o workflow
   [`.github/workflows/publicar-pages.yml`](.github/workflows/publicar-pages.yml)
   faz build, gera o diretório `site/` e publica via `actions/deploy-pages`.

## Como publicar uma nova versão

O workflow é disparado ao enviar uma tag `v*` e publica o plugin no GitHub
Pages.

1. **Atualize a versão** no `pom.xml`:

   ```xml
   <version>1.1.1</version>
   ```

   Use SemVer (`MAJOR.MINOR.PATCH`). A tag deve ser exatamente `v` + essa
   versão. Não edite `plugin.version` no `plugin.properties` (ele usa
   `${project.version}`). Se a nova versão exigir uma versão mínima do
   NexusMod, ajuste `plugin.minAppVersion` em `plugin.properties`.

2. **Faça commit e push** da alteração na branch `main`:

   ```bash
   git add pom.xml src/main/resources/plugin.properties
   git commit -m "Bump plugin version to 1.1.1"
   git push origin main
   ```

3. **Crie e envie a tag** correspondente. Prefira tag anotada para que a
   mensagem seja publicada em `<notes>` no `plugin.xml`:

   ```bash
   git tag -a v1.1.1 -m "Descrição da mudança."
   git push origin v1.1.1
   ```

4. O workflow irá automaticamente:
   - instalar `nexusmod-api` da base `girotodenis/NexusMod`;
   - compilar o plugin e gerar `target/plugin-icons-<versao>.jar`;
   - validar que a versão gerada em `target/classes/plugin.properties` é igual
     à tag;
   - gerar `site/index.html`, `site/plugin.xml`, `site/SHA256SUMS.txt` e
     `site/releases/icons-plugin-<versao>.jar`;
   - publicar `site/` no GitHub Pages.

   O `site/plugin.xml` contém todos os metadados da versão publicada:
   `version`, `downloadUrl`, `sha256`, `sizeBytes`, `minAppVersion`, `notes`
   (mensagem da tag) e `publishedAt`.

Saída publicada:

```text
https://girotodenis.github.io/plugin-icons/
https://girotodenis.github.io/plugin-icons/plugin.xml
https://girotodenis.github.io/plugin-icons/SHA256SUMS.txt
https://girotodenis.github.io/plugin-icons/releases/icons-plugin-1.1.1.jar
```

## Gerar o site localmente (opcional)

```bash
mvn -B test package
python3 scripts/gerar-site.py \
  --jar target/plugin-icons-1.1.1.jar \
  --properties target/classes/plugin.properties \
  --version 1.1.1 \
  --notes "Descrição da mudança." \
  --output site
```

## Catálogo XML

O catálogo central do NexusMod guarda apenas os dados de descoberta do
plugin (`id`, nome, descrição e URL). Os metadados da versão publicada ficam
no `plugin.xml` do próprio repositório do plugin, gerado pelo workflow:

```xml
<plugin id="icons-plugin">
  <name>Icons</name>
  <description>Temas de icones publicos (dark e light): Lucide, Tabler e Bootstrap</description>
  <url>https://girotodenis.github.io/plugin-icons/</url>
</plugin>
```

O app consulta `https://girotodenis.github.io/plugin-icons/plugin.xml` para
obter `version`, `downloadUrl`, `sha256`, `sizeBytes`, `minAppVersion`,
`notes` e `publishedAt`. Por isso, depois que o plugin já está cadastrado no
catálogo, **publicar uma nova versão não exige alterar o catálogo central**:
basta enviar a nova tag do plugin. Plugins dependentes, como `teste-plugin`,
instalam o `icons-plugin` automaticamente a partir dessa entrada.

Se precisar ajustar nome, descrição ou URL no catálogo central, use o script
do repositório de catálogo:

```bash
python3 scripts/atualizar-catalogo.py \
  --id icons-plugin \
  --name "Icons" \
  --description "Temas de icones publicos (dark e light): Lucide, Tabler e Bootstrap" \
  --url https://girotodenis.github.io/plugin-icons/
```

## Estrutura do repositório

```text
plugin-icons/
├── .github/workflows/publicar-pages.yml   # build + deploy no GitHub Pages
├── scripts/gerar-site.py                  # gera site/, plugin.xml e SHA256SUMS.txt
├── src/main/java/...                      # código do plugin (PF4J) e catálogo
├── src/main/resources/icons/...           # SVGs dark/light e catalog.properties
├── src/main/resources/META-INF/licenses/  # licenças dos conjuntos públicos
├── src/main/resources/plugin.properties   # descritor (inclui homepage e minAppVersion)
├── pom.xml                                # build standalone (Java 25)
└── README.md
```
