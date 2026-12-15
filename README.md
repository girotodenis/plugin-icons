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
- Acesso à API base do NexusMod (`pf4j-common` versão `0.0.1`) no repositório
  Maven local. Na primeira vez (ou após mudanças na base):

```bash
git clone https://github.com/girotodenis/NexusMod.git
cd NexusMod
mvn -B -pl pf4j-common -am install -DskipTests
```

## Compilar localmente

```bash
mvn -B test package
```

O JAR é gerado em `target/plugin-icons-<versao>.jar`.

## Publicar no GitHub Pages

1. Crie o repositório `girotodenis/plugin-icons` e envie a branch `main`.
2. Em **Settings → Pages**, selecione **Source: GitHub Actions**.
3. Atualize `<version>` no `pom.xml`, faça commit/push e crie a tag `v<versao>`.
4. O workflow [`.github/workflows/publicar-pages.yml`](.github/workflows/publicar-pages.yml)
   instala `pf4j-common`, compila o plugin, gera `site/` e publica no GitHub Pages.

Saída publicada:

```text
https://girotodenis.github.io/plugin-icons/
https://girotodenis.github.io/plugin-icons/plugin.xml
https://girotodenis.github.io/plugin-icons/SHA256SUMS.txt
https://girotodenis.github.io/plugin-icons/releases/icons-plugin-1.0.0.jar
```

## Gerar o site localmente (opcional)

```bash
mvn -B test package
python3 scripts/gerar-site.py \
  --jar target/plugin-icons-1.0.0.jar \
  --properties target/classes/plugin.properties \
  --version 1.0.0 \
  --output site
```

## Registrar no catálogo XML

Adicione uma entrada `icons-plugin` no `plugins.xml` central com a versão,
`sha256` e `sizeBytes` do JAR publicado, para que plugins dependentes (como o
`teste-plugin`) tenham a dependência instalada automaticamente.

## Estrutura do repositório

```text
plugin-icons/
├── .github/workflows/publicar-pages.yml   # build + deploy no GitHub Pages
├── scripts/gerar-site.py                  # gera site/, plugin.xml e SHA256SUMS.txt
├── src/main/java/...                      # código do plugin (PF4J) e catálogo
├── src/main/resources/icons/...           # SVGs dark/light e catalog.properties
├── src/main/resources/META-INF/licenses/  # licenças dos conjuntos públicos
├── src/main/resources/plugin.properties   # descritor (inclui plugin.homepage)
├── pom.xml                                # build standalone (Java 25)
└── README.md
```
