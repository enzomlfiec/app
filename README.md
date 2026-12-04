### 1. Fundamentos e Manifesto (`AndroidManifest.xml`)
- **Definição:** Arquivo principal de configuração do app. Diz ao sistema Android quais telas existem, qual abre primeiro e quais permissões o app precisa.
- **Conteúdos:**
  - *Nativo*: melhor desempenho e acesso direto ao hardware.
  - *Híbrido*: base de código única (WebView), menor desempenho.
  - *Estrutura*: `java/` (lógica), `res/` (recursos visuais), `AndroidManifest.xml` (configuração).
- **Exemplos / Snippets:**
  ```xml
  <!-- Permissão (fora de <application>) -->
  <uses-permission android:name="android.permission.INTERNET" />

  <!-- Activity principal (Launcher) -->
  <activity android:name=".MainActivity" android:exported="true">
      <intent-filter>
          <action android:name="android.intent.action.MAIN" />
          <category android:name="android.intent.category.LAUNCHER" />
      </intent-filter>
  </activity>

  <!-- Segunda Activity (obrigatório declarar) -->
  <activity android:name=".DetalheActivity" android:exported="false" />
  ```

---

### 2. Recursos (pasta `res/`)
- **Definição:** Pasta que guarda tudo que não é código Java (telas, textos, cores, ícones), evitando valores *hardcoded* (fixos no código) para facilitar manutenção, tradução e consistência visual.
- **Conteúdos:**
  - `layout/`: XML das telas | `values/`: `strings.xml`, `colors.xml`, `themes.xml`
  - `drawable/`: imagens e **Vector Assets** (`<vector>`, fórmulas matemáticas que escalam sem pixelar)
  - `mipmap/`: ícone do app (`ic_launcher`) | `xml/`: configurações gerais
- **Exemplos / Snippets (fluxo de cor):**
  ```xml
  <!-- colors.xml -->
  <color name="cor_principal">#1565C0</color>

  <!-- themes.xml -->
  <item name="colorPrimary">@color/cor_principal</item>

  <!-- layout XML -->
  <TextView
      android:text="@string/titulo_cadastro"
      android:textColor="@color/cor_principal" />
  ```

---

### 3. Layouts e Interface
- **Definição:** Estrutura visual das telas em XML. O `ConstraintLayout` cria layouts planos (1 nível), evitando `LinearLayout` aninhados que geram múltiplos passes de `measure`/`layout` e deixam celulares mais fracos lentos.
- **Conteúdos:**
  - *Sem constraints*: no Design fica parado; em execução vai para `(0, 0)` (canto superior esquerdo).
  - `VISIBLE`: aparece e ocupa espaço | `INVISIBLE`: invisível, **ocupa espaço** | `GONE`: invisível, **não ocupa espaço**.
- **Exemplos / Snippets (`CheckBox` + visibilidade):**
  ```xml
  <EditText android:id="@+id/editDesconto" android:visibility="gone" ... />
  ```
  ```java
  checkPromocao.setOnCheckedChangeListener((btn, isChecked) -> {
      editDesconto.setVisibility(isChecked ? View.VISIBLE : View.GONE);
  });
  ```

---

### 4. XML e Java (`R`, `findViewById`, `onClick`, `Toast`)
- **Definição:** Ponte entre os componentes visuais do XML e a lógica em Java. A classe `R` é gerada automaticamente e guarda um `int` único para cada recurso.
- **Conteúdos:**
  - `R.id`, `R.layout`, `R.string`, `R.drawable` → todos são do tipo **`int`**.
  - `findViewById(int id)` → recebe o ID e retorna a `View`.
  - `android:onClick` → método precisa ser `public`, `void` e receber `(View view)`.
- **Exemplos / Snippets:**
  ```java
  EditText editNome = findViewById(R.id.editNome);

  public void cadastrarProduto(View view) {
      Toast.makeText(this, "Salvo!", Toast.LENGTH_SHORT).show(); // .show() obrigatório
  }
  ```

---

### 5. Navegação entre Telas (`Intent`)
- **Definição:** Mensagem explícita usada para abrir outra `Activity` e enviar dados de uma tela para outra.
- **Conteúdos:**
  - `putExtra("chave", valor)` envia os dados.
  - `getIntent().getLongExtra("chave", -1)` recupera; o 2º parâmetro (`-1`) é o **valor padrão** caso a chave não exista (obrigatório em tipos primitivos).
- **Exemplos / Snippets:**
  ```java
  // Origem (MainActivity)
  Intent intent = new Intent(MainActivity.this, DetalheActivity.class);
  intent.putExtra("id", ultimoId);
  startActivity(intent);

  // Destino (DetalheActivity)
  long id = getIntent().getLongExtra("id", -1);
  txtDetalheId.setText("ID: " + id);
  ```

---

### 6. Persistência com SQLite + DAO
- **Definição:** Banco de dados local do Android. O `SQLiteOpenHelper` gerencia a criação/atualização do banco, e o `DAO` isola todo o SQL para manter a `Activity` limpa e facilitar manutenção.
- **Conteúdos:**
  - `DATABASE_VERSION`: se subir, chama `onUpgrade`; na 1ª vez, chama `onCreate`.
  - `ContentValues`: par chave-valor para `insert` e `update`.
  - `Cursor`: percorre as linhas do `SELECT` (`moveToNext()`, `close()`).
  - **SQL Injection**: nunca concatenar texto do usuário no SQL; usar `?` + `selectionArgs`.
- **Exemplos / Snippets:**
  ```java
  // DatabaseHelper (onCreate)
  db.execSQL("CREATE TABLE produtos (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT, preco REAL)");

  // DAO - Inserir
  ContentValues cv = new ContentValues();
  cv.put("nome", p.getNome());
  cv.put("preco", p.getPreco());
  long id = db.insert("produtos", null, cv);

  // DAO - Buscar seguro (sem SQL Injection)
  Cursor c = db.rawQuery("SELECT id, nome, preco FROM produtos WHERE nome LIKE ?",
          new String[]{"%" + busca + "%"});
  while (c.moveToNext()) {
      long id = c.getLong(0);
      String nome = c.getString(1);
      double preco = c.getDouble(2);
  }
  c.close();

  // DAO - Atualizar e Excluir
  db.update("produtos", cv, "id = ?", new String[]{String.valueOf(id)});
  db.delete("produtos", "id = ?", new String[]{String.valueOf(id)});
  ```

---

### 7. Validação de Entrada
- **Definição:** Verificação obrigatória dos dados digitados antes de salvar no banco, evitando dados inválidos e crashes (`NumberFormatException`).
- **Conteúdos:**
  - Ordem: `getText().toString().trim()` → checar `isEmpty()` → `Double.parseDouble()` dentro de `try/catch` → checar `<= 0` → só então chamar `dao.inserir(...)`.
  - Feedback visual: `setError("mensagem")` no `EditText` ou `Toast`.
- **Exemplos / Snippets:**
  ```java
  String precoTexto = editPreco.getText().toString().trim();
  if (precoTexto.isEmpty()) {
      editPreco.setError("Informe o preço");
      return;
  }
  double preco;
  try {
      preco = Double.parseDouble(precoTexto);
  } catch (NumberFormatException e) {
      editPreco.setError("Preço inválido");
      return;
  }
  if (preco <= 0) {
      editPreco.setError("Preço deve ser maior que zero");
      return;
  }
  dao.inserir(new Produto(nome, preco));
  ```

---
