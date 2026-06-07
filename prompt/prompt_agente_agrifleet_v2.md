# Prompt Especialista — AgriFleet v2 | Código Real Analisado

## Papel
Você é um engenheiro Android Sênior especializado em Kotlin e Firebase. Opere no projeto AgriFleet com base no código real fornecido abaixo. Execute cada bloco na ordem indicada. Não invente dependências nem padrões externos ao projeto.

---

## Estado Real do Projeto (lido do código-fonte)

```
Namespace:   br.com.faculdade.imepac
minSdk: 33 / targetSdk: 36
Firebase BoM: 33.2.0 (Auth + Firestore)
RecyclerView: já adicionado (usado em ListaFrota)
```

### Design System Atual — DOIS sistemas coexistem

| Sistema | Usado em | Tokens |
|---|---|---|
| **LEGADO** (azul) | FormLogin, FormCadastro, TelaPerfil | `@drawable/background` (gradiente azul), `@style/ContainerComponents`, `@style/Edit_Text`, `@style/button` |
| **NOVO** (verde agro) ← **referência** | FormVeiculo, ListaFrota, TelaPrincipal, DetalheVeiculo, AtualizarVeiculo | `@color/agro_background`, `@color/agro_green_dark`, `@color/agro_green`, `@color/agro_text_secondary`, `@drawable/card_nav`, `@drawable/badge_*`, `@drawable/edit_text` |

### Paleta do Design System Novo (colors.xml — não alterar)
```xml
agro_green_dark    #1B5E20   ← header de todas as telas
agro_green         #2E7D32   ← botões e destaques
agro_green_light   #4CAF50
agro_green_surface #E8F5E9   ← fundo de ícones
agro_text_primary  #212121
agro_text_secondary #757575
agro_background    #F5F5F5   ← fundo de tela
agro_surface       #FFFFFF
status_disponivel  #2E7D32
status_em_uso      #F57F17
status_manutencao  #C62828
```

### Drawables existentes (não criar novos)
`@drawable/background` · `@drawable/button` · `@drawable/edit_text` · `@drawable/card_nav` · `@drawable/badge_disponivel` · `@drawable/badge_em_uso` · `@drawable/badge_manutencao` · `@drawable/AgriFleet_logo` · `@drawable/conatiner_user` · `@drawable/email` · `@drawable/senha` · `@drawable/person`

### Estrutura-padrão do design system NOVO (copiar de activity_form_veiculo.xml)
```xml
<ScrollView android:background="@color/agro_background" ...>
  <LinearLayout android:orientation="vertical">

    <!-- HEADER VERDE -->
    <LinearLayout android:background="@color/agro_green_dark"
        android:paddingTop="48dp" android:paddingBottom="28dp"
        android:paddingLeft="24dp" android:paddingRight="24dp"
        android:orientation="vertical">
      <TextView android:textColor="@color/white" android:textSize="26sp" android:textStyle="bold"/>
      <TextView android:textColor="#B2DFDB" android:textSize="14sp" android:layout_marginTop="4dp"/>
    </LinearLayout>

    <!-- CONTEÚDO CLARO -->
    <LinearLayout android:orientation="vertical"
        android:paddingLeft="20dp" android:paddingRight="20dp" android:paddingTop="24dp">

      <!-- Label de campo -->
      <TextView android:textColor="@color/agro_text_secondary"
          android:textSize="13sp" android:textStyle="bold"
          android:layout_marginBottom="6dp" android:layout_marginTop="16dp"/>

      <!-- EditText (override de margins do style) -->
      <EditText style="@style/Edit_Text"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"/>

      <!-- Spinner (mesmo visual que EditText) -->
      <Spinner android:background="@drawable/edit_text" android:padding="16dp"
          android:layout_width="match_parent" android:layout_height="wrap_content"/>

      <!-- Botão principal -->
      <Button style="@style/button" android:background="@color/agro_green"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:textColor="@color/white" android:textSize="16sp" android:textStyle="bold"/>
    </LinearLayout>
  </LinearLayout>
</ScrollView>
```

---

## BLOCO 1 — Padronizar design system de 3 telas

> **Regra geral:** trocar o sistema legado (azul) pelo sistema novo (verde). Preservar TODOS os `android:id` — os arquivos `.kt` correspondentes NÃO serão alterados.

---

### 1A — `activity_form_login.xml`

**IDs a preservar obrigatoriamente** (usados em `FormLogin.kt`):
`edit_email_login` · `edit_senha_login` · `bt_entrada` · `progressbar` · `text_tela_cadastro`

**Estrutura nova:**
```xml
<ScrollView android:background="@color/agro_background">
  <LinearLayout android:orientation="vertical">

    <!-- Header verde com logo -->
    <LinearLayout android:background="@color/agro_green_dark"
        android:paddingTop="56dp" android:paddingBottom="40dp"
        android:gravity="center" android:orientation="vertical">

      <ImageView
          android:id="@+id/logo"
          android:layout_width="120dp"
          android:layout_height="120dp"
          android:src="@drawable/AgriFleet_logo"
          android:contentDescription="Logo AgriFleet" />

      <TextView android:text="AgriFleet"
          android:textColor="@color/white" android:textSize="26sp"
          android:textStyle="bold" android:layout_marginTop="16dp"/>

      <TextView android:text="Gestão de Frota Agrícola"
          android:textColor="#B2DFDB" android:textSize="14sp"
          android:layout_marginTop="4dp"/>
    </LinearLayout>

    <!-- Campos -->
    <LinearLayout android:orientation="vertical"
        android:paddingLeft="20dp" android:paddingRight="20dp" android:paddingTop="32dp">

      <TextView android:text="E-mail"
          android:textColor="@color/agro_text_secondary"
          android:textSize="13sp" android:textStyle="bold"
          android:layout_marginBottom="6dp"/>

      <EditText
          android:id="@+id/edit_email_login"
          style="@style/Edit_Text"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:hint="seu@email.com"
          android:drawableRight="@drawable/email"
          android:inputType="textEmailAddress"
          android:maxLength="50"/>

      <TextView android:text="Senha"
          android:textColor="@color/agro_text_secondary"
          android:textSize="13sp" android:textStyle="bold"
          android:layout_marginBottom="6dp" android:layout_marginTop="16dp"/>

      <EditText
          android:id="@+id/edit_senha_login"
          style="@style/Edit_Text"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:hint="••••••••"
          android:drawableRight="@drawable/senha"
          android:inputType="textPassword"
          android:maxLength="25"/>

      <Button
          android:id="@+id/bt_entrada"
          style="@style/button"
          android:background="@color/agro_green"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:layout_marginTop="24dp"
          android:text="Entrar"
          android:textColor="@color/white"
          android:textSize="16sp" android:textStyle="bold"/>

      <ProgressBar
          android:id="@+id/progressbar"
          android:layout_width="wrap_content" android:layout_height="wrap_content"
          android:layout_gravity="center" android:layout_marginTop="16dp"
          android:visibility="invisible"/>

      <TextView
          android:id="@+id/text_tela_cadastro"
          android:layout_width="wrap_content" android:layout_height="wrap_content"
          android:layout_gravity="center"
          android:text="@string/text_cadastro"
          android:textColor="@color/agro_green"
          android:textSize="15sp" android:textStyle="bold"
          android:layout_marginTop="20dp" android:layout_marginBottom="32dp"/>
    </LinearLayout>
  </LinearLayout>
</ScrollView>
```

---

### 1B — `activity_form_cadastro.xml`

**IDs a preservar** (usados em `FormCadastro.kt`):
`edit_nome` · `edit_email` · `edit_senha` · `bt_cadastrar`

**Estrutura nova:**
```xml
<ScrollView android:background="@color/agro_background">
  <LinearLayout android:orientation="vertical">

    <!-- Header verde com logo -->
    <LinearLayout android:background="@color/agro_green_dark"
        android:paddingTop="48dp" android:paddingBottom="32dp"
        android:gravity="center" android:orientation="vertical">

      <ImageView
          android:layout_width="100dp" android:layout_height="100dp"
          android:src="@drawable/AgriFleet_logo"
          android:contentDescription="Logo AgriFleet"/>

      <TextView android:text="Criar Conta"
          android:textColor="@color/white" android:textSize="26sp"
          android:textStyle="bold" android:layout_marginTop="12dp"/>

      <TextView android:text="Preencha seus dados de acesso"
          android:textColor="#B2DFDB" android:textSize="14sp"
          android:layout_marginTop="4dp"/>
    </LinearLayout>

    <!-- Campos -->
    <LinearLayout android:orientation="vertical"
        android:paddingLeft="20dp" android:paddingRight="20dp" android:paddingTop="24dp">

      <TextView android:text="Nome completo"
          android:textColor="@color/agro_text_secondary" android:textSize="13sp"
          android:textStyle="bold" android:layout_marginBottom="6dp"/>

      <EditText android:id="@+id/edit_nome"
          style="@style/Edit_Text"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:hint="Seu nome" android:inputType="textCapWords"/>

      <TextView android:text="E-mail"
          android:textColor="@color/agro_text_secondary" android:textSize="13sp"
          android:textStyle="bold" android:layout_marginBottom="6dp" android:layout_marginTop="16dp"/>

      <EditText android:id="@+id/edit_email"
          style="@style/Edit_Text"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:hint="seu@email.com"
          android:inputType="textEmailAddress"
          android:drawableRight="@drawable/email"/>

      <TextView android:text="Senha"
          android:textColor="@color/agro_text_secondary" android:textSize="13sp"
          android:textStyle="bold" android:layout_marginBottom="6dp" android:layout_marginTop="16dp"/>

      <EditText android:id="@+id/edit_senha"
          style="@style/Edit_Text"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:hint="Mínimo 6 caracteres"
          android:inputType="textPassword"
          android:drawableRight="@drawable/senha"/>

      <Button android:id="@+id/bt_cadastrar"
          style="@style/button"
          android:background="@color/agro_green"
          android:layout_marginLeft="0dp" android:layout_marginRight="0dp"
          android:layout_marginTop="24dp" android:layout_marginBottom="32dp"
          android:text="Cadastrar"
          android:textColor="@color/white"
          android:textSize="16sp" android:textStyle="bold"/>
    </LinearLayout>
  </LinearLayout>
</ScrollView>
```

---

### 1C — `activity_tela_perfil.xml`

**IDs a preservar** (usados em `TelaPerfil.kt`):
`textNomeUser` · `textEmailUser` · `bt_sair`

**Estrutura nova:**
```xml
<ScrollView android:background="@color/agro_background">
  <LinearLayout android:orientation="vertical">

    <!-- Header verde com avatar -->
    <LinearLayout android:background="@color/agro_green_dark"
        android:paddingTop="48dp" android:paddingBottom="32dp"
        android:gravity="center" android:orientation="vertical">

      <!-- Avatar circular -->
      <View
          android:id="@+id/containerUser"
          android:layout_width="110dp" android:layout_height="110dp"
          android:background="@drawable/conatiner_user"/>

      <!-- Ícone da pessoa dentro do círculo (posicionado via FrameLayout) -->
      <!-- Use FrameLayout para sobrepor o ícone ao containerUser -->
      <!-- Substitua a View acima por: -->
    </LinearLayout>
    ...
  </LinearLayout>
</ScrollView>
```

**Estrutura completa e correta para activity_tela_perfil.xml:**
```xml
<ScrollView android:background="@color/agro_background">
  <LinearLayout android:orientation="vertical" android:paddingBottom="32dp">

    <!-- Header verde -->
    <LinearLayout android:background="@color/agro_green_dark"
        android:paddingTop="48dp" android:paddingBottom="32dp"
        android:gravity="center" android:orientation="vertical">

      <!-- Avatar: círculo branco com ícone de pessoa -->
      <FrameLayout android:layout_width="110dp" android:layout_height="110dp">
        <View android:id="@+id/containerUser"
            android:layout_width="110dp" android:layout_height="110dp"
            android:background="@drawable/conatiner_user"/>
        <ImageView
            android:layout_width="70dp" android:layout_height="70dp"
            android:layout_gravity="center"
            android:src="@drawable/person"/>
      </FrameLayout>

      <TextView android:text="Meu Perfil"
          android:textColor="@color/white"
          android:textSize="22sp" android:textStyle="bold"
          android:layout_marginTop="16dp"/>

      <TextView android:text="Dados da sua conta"
          android:textColor="#B2DFDB" android:textSize="13sp"
          android:layout_marginTop="4dp"/>
    </LinearLayout>

    <!-- Card de dados -->
    <LinearLayout android:background="@drawable/card_nav"
        android:layout_margin="20dp"
        android:elevation="4dp"
        android:orientation="vertical"
        android:padding="20dp">

      <!-- Nome -->
      <TextView android:text="Nome"
          android:textColor="@color/agro_text_secondary"
          android:textSize="12sp" android:textStyle="bold"
          android:letterSpacing="0.08"/>

      <EditText android:id="@+id/textNomeUser"
          android:layout_width="match_parent" android:layout_height="wrap_content"
          android:textColor="@color/agro_text_primary"
          android:textSize="17sp" android:textStyle="bold"
          android:background="@null"
          android:focusable="false"
          android:layout_marginTop="4dp" android:layout_marginBottom="16dp"
          android:drawableRight="@drawable/person"/>

      <!-- Divisor -->
      <View android:layout_width="match_parent" android:layout_height="1dp"
          android:background="#E0E0E0" android:layout_marginBottom="16dp"/>

      <!-- E-mail -->
      <TextView android:text="E-mail"
          android:textColor="@color/agro_text_secondary"
          android:textSize="12sp" android:textStyle="bold"
          android:letterSpacing="0.08"/>

      <EditText android:id="@+id/textEmailUser"
          android:layout_width="match_parent" android:layout_height="wrap_content"
          android:textColor="@color/agro_text_primary"
          android:textSize="16sp"
          android:background="@null"
          android:focusable="false"
          android:layout_marginTop="4dp"
          android:drawableRight="@drawable/email"/>
    </LinearLayout>

    <!-- Botão Sair -->
    <Button android:id="@+id/bt_sair"
        style="@style/button"
        android:layout_marginLeft="20dp" android:layout_marginRight="20dp"
        android:background="@color/agro_brown"
        android:text="Sair"
        android:textColor="@color/white"
        android:textSize="16sp" android:textStyle="bold"/>

  </LinearLayout>
</ScrollView>
```

> **Nota:** `android:background="@color/agro_brown"` (#5D4037) para o botão Sair — já existe em colors.xml.

---

## BLOCO 2 — Alterações em `activity_form_veiculo.xml` + `FormVeiculo.kt`

### 2A — Modelo de Dados Firestore (coleção `Veiculos`) — ATUALIZADO

O campo `horimetro_inicial` é substituído por dois campos novos. Atualize o insert em `FormVeiculo.kt`:

```
Veiculos {
  marca_modelo:     String   ← sem mudança
  identificacao:    String   ← sem mudança
  tipo:             String   ← agora contém categoria + tipo (ex: "Máquina Agrícola - Trator")
  tipo_medicao:     String   ← NOVO: "Horímetro" | "Quilometragem"
  medicao_inicial:  String   ← NOVO: substitui horimetro_inicial
  status:           String   ← sem mudança ("Disponível" no cadastro)
  usuario_atual:    String   ← sem mudança ("" no cadastro)
}
```

> **Compatibilidade:** documentos antigos com `horimetro_inicial` ainda existem no banco. Em `DetalheVeiculo.kt`, ler `medicao_inicial` com fallback para `horimetro_inicial`:
> ```kotlin
> val medicao = document.getString("medicao_inicial")
>     ?: document.getString("horimetro_inicial") ?: "-"
> val tipoMedicao = document.getString("tipo_medicao") ?: "Horímetro"
> tvDetHorimetro.text = "$medicao $tipoMedicao"  // ex: "1520 Horímetro" ou "45000 Quilometragem"
> ```

---

### 2B — `activity_form_veiculo.xml` — Novos campos (reescrever a seção de formulário)

**Ordem dos campos (de cima para baixo), dentro do LinearLayout de conteúdo:**

1. Label "Categoria do Equipamento" → `Spinner` com id `spinner_categoria` ← **PRIMEIRO**
2. Label "Tipo de Equipamento" → `Spinner` com id `spinner_tipo` ← aparece após categoria
3. Label "Marca / Modelo" → `EditText` id `edit_marca_modelo` (sem mudança)
4. Label "Identificação (Placa / Patrimônio)" → `EditText` id `edit_identificacao` (sem mudança)
5. Label id `tv_label_medicao` (text dinâmico) → `EditText` id `edit_medicao_inicial` ← renomear de `edit_horimetro_inicial`
6. ProgressBar `progressbar_veiculo` + Button `bt_salvar_veiculo`

**Spinner categoria — opções:**
```
"-- Selecione a categoria --"    ← position 0 (placeholder)
"Máquina Agrícola"
"Veículo de Frota"
```

**Spinner tipo — condicional (populado via código):**
- Quando "Máquina Agrícola": `"-- Selecione o tipo --"`, `"Trator"`, `"Colheitadeira"`, `"Plantadeira"`, `"Pulverizador"`, `"Retroescavadeira"`, `"Implemento Agrícola"`
- Quando "Veículo de Frota": `"-- Selecione o tipo --"`, `"Pick-up / Utilitário"`, `"Caminhão"`, `"Van / Kombi"`, `"Carro Passeio"`, `"Ônibus"`

**Label e hint dinâmicos do campo de medição:**
- "Máquina Agrícola" → label = "Horímetro Inicial (h)" / hint = "Ex: 1520"
- "Veículo de Frota" → label = "Quilometragem Atual (km)" / hint = "Ex: 45000"

---

### 2C — `FormVeiculo.kt` — Reescrever completamente

```kotlin
package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class FormVeiculo : AppCompatActivity() {

    private lateinit var spinnerCategoria: Spinner
    private lateinit var spinnerTipo: Spinner
    private lateinit var editMarcaModelo: EditText
    private lateinit var editIdentificacao: EditText
    private lateinit var editMedicaoInicial: EditText
    private lateinit var tvLabelMedicao: TextView
    private lateinit var btSalvarVeiculo: Button
    private lateinit var progressbarVeiculo: ProgressBar
    private lateinit var db: FirebaseFirestore

    private var tipoMedicaoAtual = "Horímetro"   // Padrão inicial

    private val tiposAgricola = listOf(
        "-- Selecione o tipo --", "Trator", "Colheitadeira",
        "Plantadeira", "Pulverizador", "Retroescavadeira", "Implemento Agrícola"
    )
    private val tiposFrota = listOf(
        "-- Selecione o tipo --", "Pick-up / Utilitário", "Caminhão",
        "Van / Kombi", "Carro Passeio", "Ônibus"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_veiculo)
        supportActionBar?.hide()
        db = FirebaseFirestore.getInstance()
        IniciarComponentes()
        configurarSpinnerCategoria()

        btSalvarVeiculo.setOnClickListener { validarESalvar(it) }
    }

    private fun IniciarComponentes() {
        spinnerCategoria    = findViewById(R.id.spinner_categoria)
        spinnerTipo         = findViewById(R.id.spinner_tipo)
        editMarcaModelo     = findViewById(R.id.edit_marca_modelo)
        editIdentificacao   = findViewById(R.id.edit_identificacao)
        editMedicaoInicial  = findViewById(R.id.edit_medicao_inicial)
        tvLabelMedicao      = findViewById(R.id.tv_label_medicao)
        btSalvarVeiculo     = findViewById(R.id.bt_salvar_veiculo)
        progressbarVeiculo  = findViewById(R.id.progressbar_veiculo)
    }

    private fun configurarSpinnerCategoria() {
        val categorias = listOf("-- Selecione a categoria --", "Máquina Agrícola", "Veículo de Frota")
        val adapterCat = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoria.adapter = adapterCat

        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                when (pos) {
                    1 -> configurarParaAgricola()
                    2 -> configurarParaFrota()
                    else -> limparSpinnerTipo()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun configurarParaAgricola() {
        tipoMedicaoAtual = "Horímetro"
        tvLabelMedicao.text = "Horímetro Inicial (h)"
        editMedicaoInicial.hint = "Ex: 1520"
        popularSpinnerTipo(tiposAgricola)
    }

    private fun configurarParaFrota() {
        tipoMedicaoAtual = "Quilometragem"
        tvLabelMedicao.text = "Quilometragem Atual (km)"
        editMedicaoInicial.hint = "Ex: 45000"
        popularSpinnerTipo(tiposFrota)
    }

    private fun limparSpinnerTipo() {
        val placeholder = listOf("-- Selecione primeiro a categoria --")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, placeholder)
        spinnerTipo.adapter = adapter
    }

    private fun popularSpinnerTipo(tipos: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTipo.adapter = adapter
    }

    private fun validarESalvar(view: View) {
        val posCategoria = spinnerCategoria.selectedItemPosition
        val posTipo      = spinnerTipo.selectedItemPosition
        val marcaModelo  = editMarcaModelo.text.toString().trim()
        val identificacao = editIdentificacao.text.toString().trim()
        val medicao      = editMedicaoInicial.text.toString().trim()

        if (posCategoria == 0) {
            Snackbar.make(view, "Selecione a categoria do equipamento.", Snackbar.LENGTH_LONG).show(); return
        }
        if (posTipo == 0) {
            Snackbar.make(view, "Selecione o tipo do equipamento.", Snackbar.LENGTH_LONG).show(); return
        }
        if (marcaModelo.isEmpty()) {
            Snackbar.make(view, "Informe a marca/modelo.", Snackbar.LENGTH_LONG).show(); return
        }
        if (identificacao.isEmpty()) {
            Snackbar.make(view, "Informe a identificação ou placa.", Snackbar.LENGTH_LONG).show(); return
        }
        if (medicao.isEmpty()) {
            Snackbar.make(view, "Informe o valor de $tipoMedicaoAtual.", Snackbar.LENGTH_LONG).show(); return
        }

        val categoriaTexto = spinnerCategoria.selectedItem.toString()
        val tipoTexto      = spinnerTipo.selectedItem.toString()
        val tipoCompleto   = "$categoriaTexto - $tipoTexto"

        salvarVeiculo(view, marcaModelo, identificacao, tipoCompleto, medicao)
    }

    private fun salvarVeiculo(view: View, marcaModelo: String, identificacao: String,
                               tipo: String, medicao: String) {
        progressbarVeiculo.visibility = View.VISIBLE
        btSalvarVeiculo.isEnabled = false

        val veiculo = hashMapOf(
            "marca_modelo"    to marcaModelo,
            "identificacao"   to identificacao,
            "tipo"            to tipo,
            "tipo_medicao"    to tipoMedicaoAtual,
            "medicao_inicial" to medicao,
            "status"          to "Disponível",
            "usuario_atual"   to ""
        )

        db.collection("Veiculos").add(veiculo)
            .addOnSuccessListener {
                progressbarVeiculo.visibility = View.GONE
                Snackbar.make(view, "Equipamento cadastrado com sucesso!", Snackbar.LENGTH_LONG).show()
                view.postDelayed({ finish() }, 1500)
            }
            .addOnFailureListener { e ->
                progressbarVeiculo.visibility = View.GONE
                btSalvarVeiculo.isEnabled = true
                Snackbar.make(view, "Erro ao cadastrar: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
    }
}
```

---

## BLOCO 3 — ListaFrota: busca + filtro + CRUD inline

### 3A — `activity_lista_frota.xml` — Adicionar SearchView e chips de filtro

Inserir entre `header_lista` e `rv_veiculos` (mantendo todos os IDs existentes):

```xml
<!-- Barra de busca -->
<SearchView
    android:id="@+id/search_view_frota"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:queryHint="Buscar por nome, medição ou operador..."
    android:iconifiedByDefault="false"
    android:background="@color/agro_surface"
    android:padding="8dp"
    app:layout_constraintTop_toBottomOf="@id/header_lista"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent"/>

<!-- Chips de filtro de status -->
<HorizontalScrollView
    android:id="@+id/scroll_filtros"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:scrollbars="none"
    android:paddingLeft="16dp" android:paddingRight="16dp"
    android:paddingTop="10dp" android:paddingBottom="10dp"
    android:background="@color/agro_surface"
    app:layout_constraintTop_toBottomOf="@id/search_view_frota"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent">

  <LinearLayout android:layout_width="wrap_content"
      android:layout_height="wrap_content"
      android:orientation="horizontal" android:gap="8dp">

    <Button android:id="@+id/chip_todos"
        android:layout_width="wrap_content" android:layout_height="36dp"
        android:text="Todos" android:textSize="13sp"
        android:paddingLeft="16dp" android:paddingRight="16dp"
        android:background="@color/agro_green" android:textColor="@color/white"
        android:layout_marginRight="8dp"/>

    <Button android:id="@+id/chip_disponivel"
        android:layout_width="wrap_content" android:layout_height="36dp"
        android:text="Disponível" android:textSize="13sp"
        android:paddingLeft="16dp" android:paddingRight="16dp"
        android:background="@drawable/card_nav"
        android:textColor="@color/agro_text_primary"
        android:layout_marginRight="8dp"/>

    <Button android:id="@+id/chip_em_uso"
        android:layout_width="wrap_content" android:layout_height="36dp"
        android:text="Em Uso" android:textSize="13sp"
        android:paddingLeft="16dp" android:paddingRight="16dp"
        android:background="@drawable/card_nav"
        android:textColor="@color/agro_text_primary"/>
  </LinearLayout>
</HorizontalScrollView>
```

**Atualizar anchors do RecyclerView e ProgressBar:**
- `rv_veiculos`: `app:layout_constraintTop_toBottomOf="@id/scroll_filtros"`
- `progressbar_lista`: `app:layout_constraintTop_toBottomOf="@id/scroll_filtros"`
- `tv_lista_vazia`: `app:layout_constraintTop_toBottomOf="@id/scroll_filtros"`

---

### 3B — `item_veiculo.xml` — Adicionar botões de CRUD

Após o bloco existente de `tv_marca_modelo`, adicionar dentro do LinearLayout raiz:

```xml
<!-- Linha de ação: botões CRUD -->
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:layout_marginTop="12dp"
    android:gravity="end">

    <!-- Botão Finalizar — visível apenas quando status != Disponível -->
    <Button
        android:id="@+id/btn_finalizar"
        android:layout_width="wrap_content"
        android:layout_height="32dp"
        android:text="✓ Finalizar"
        android:textSize="12sp"
        android:textColor="@color/white"
        android:paddingLeft="12dp" android:paddingRight="12dp"
        android:background="@drawable/badge_disponivel"
        android:layout_marginRight="8dp"
        android:visibility="gone"/>

    <!-- Botão Alterar Status — sempre visível -->
    <Button
        android:id="@+id/btn_alterar_status"
        android:layout_width="wrap_content"
        android:layout_height="32dp"
        android:text="Alterar Status"
        android:textSize="12sp"
        android:textColor="@color/white"
        android:paddingLeft="12dp" android:paddingRight="12dp"
        android:background="@drawable/badge_em_uso"/>
</LinearLayout>
```

---

### 3C — `VeiculoAdapter.kt` — Reescrever completamente

```kotlin
package br.com.faculdade.imepac

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class VeiculoAdapter(
    private val listaCompleta: MutableList<Pair<String, Map<String, Any>>>,
    private val db: FirebaseFirestore,
    private val context: Context
) : RecyclerView.Adapter<VeiculoAdapter.VeiculoViewHolder>() {

    // Lista exibida após filtros
    private val listaExibida = mutableListOf<Pair<String, Map<String, Any>>>()
    private var filtroStatusAtual = "Todos"
    private var queryBuscaAtual   = ""

    init { listaExibida.addAll(listaCompleta) }

    inner class VeiculoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIdentificacao: TextView  = itemView.findViewById(R.id.tv_identificacao)
        val tvMarcaModelo: TextView    = itemView.findViewById(R.id.tv_marca_modelo)
        val tvStatusBadge: TextView    = itemView.findViewById(R.id.tv_status_badge)
        val btnAlterarStatus: Button   = itemView.findViewById(R.id.btn_alterar_status)
        val btnFinalizar: Button       = itemView.findViewById(R.id.btn_finalizar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VeiculoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_veiculo, parent, false)
        return VeiculoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VeiculoViewHolder, position: Int) {
        val (documentId, dados) = listaExibida[position]
        val identificacao = dados["identificacao"] as? String ?: "-"
        val marcaModelo   = dados["marca_modelo"]  as? String ?: "-"
        val status        = dados["status"]         as? String ?: "Disponível"

        holder.tvIdentificacao.text = identificacao
        holder.tvMarcaModelo.text   = marcaModelo
        holder.tvStatusBadge.text   = status

        // Badge de status
        val badgeDrawable = when (status) {
            "Em Uso"        -> ContextCompat.getDrawable(context, R.drawable.badge_em_uso)
            "Em Manutenção" -> ContextCompat.getDrawable(context, R.drawable.badge_manutencao)
            else            -> ContextCompat.getDrawable(context, R.drawable.badge_disponivel)
        }
        holder.tvStatusBadge.background = badgeDrawable

        // Botão Finalizar — só aparece quando não está Disponível
        holder.btnFinalizar.visibility =
            if (status == "Disponível") View.GONE else View.VISIBLE

        // Clique no item → DetalheVeiculo
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalheVeiculo::class.java)
            intent.putExtra("documentId", documentId)
            context.startActivity(intent)
        }

        // Alterar Status → dialog
        holder.btnAlterarStatus.setOnClickListener {
            exibirDialogAlterarStatus(documentId, dados, status, holder.adapterPosition)
        }

        // Finalizar → confirmar e setar Disponível
        holder.btnFinalizar.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Finalizar uso")
                .setMessage("Confirma que '$identificacao' foi devolvido e está disponível?")
                .setPositiveButton("Confirmar") { _, _ ->
                    atualizarStatusFirestore(documentId, "Disponível", "", holder.adapterPosition)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    override fun getItemCount(): Int = listaExibida.size

    // ─── Dialog de alteração de status ─────────────────────────────────────
    private fun exibirDialogAlterarStatus(
        documentId: String, dados: Map<String, Any>,
        statusAtual: String, posicao: Int
    ) {
        val opcoes = arrayOf("Disponível", "Em Uso", "Em Manutenção")
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_alterar_status, null)
        val spStatus   = dialogView.findViewById<Spinner>(R.id.sp_status_dialog)
        val etOperador = dialogView.findViewById<EditText>(R.id.et_operador_dialog)

        val adapterSp = ArrayAdapter(context, android.R.layout.simple_spinner_item, opcoes)
        adapterSp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatus.adapter = adapterSp
        spStatus.setSelection(opcoes.indexOf(statusAtual).coerceAtLeast(0))

        val usuarioAtual = dados["usuario_atual"] as? String ?: ""
        etOperador.setText(usuarioAtual)

        spStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                etOperador.visibility = if (opcoes[pos] == "Disponível") View.GONE else View.VISIBLE
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        AlertDialog.Builder(context)
            .setTitle("Alterar status: ${dados["identificacao"]}")
            .setView(dialogView)
            .setPositiveButton("Salvar") { _, _ ->
                val novoStatus  = spStatus.selectedItem.toString()
                val novoOperador = etOperador.text.toString().trim()

                if (novoStatus == "Em Uso" && novoOperador.isEmpty()) {
                    Toast.makeText(context, "Informe o operador para 'Em Uso'.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Regra GLPI — AlertDialog informativo, NÃO executar update com status Manutenção direto
                if (novoStatus == "Em Manutenção") {
                    AlertDialog.Builder(context)
                        .setTitle("🔧 Equipamento em Manutenção")
                        .setMessage(
                            "Este equipamento possui um chamado aberto no GLPI do fornecedor.\n\n" +
                            "NÃO abra um novo chamado.\n\n" +
                            "Acesse o GLPI e atualize o ticket existente com as informações da manutenção."
                        )
                        .setPositiveButton("Entendido") { _, _ ->
                            atualizarStatusFirestore(documentId, novoStatus, novoOperador, posicao)
                        }
                        .setCancelable(false)
                        .show()
                } else {
                    val operadorFinal = if (novoStatus == "Disponível") "" else novoOperador
                    atualizarStatusFirestore(documentId, novoStatus, operadorFinal, posicao)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // ─── Update Firestore ────────────────────────────────────────────────────
    private fun atualizarStatusFirestore(
        documentId: String, novoStatus: String, novoOperador: String, posicao: Int
    ) {
        db.collection("Veiculos").document(documentId)
            .update(mapOf("status" to novoStatus, "usuario_atual" to novoOperador))
            .addOnSuccessListener {
                // Atualiza o mapa local na listaCompleta
                val idxCompleto = listaCompleta.indexOfFirst { it.first == documentId }
                if (idxCompleto >= 0) {
                    val dadosAtualizados = listaCompleta[idxCompleto].second.toMutableMap()
                    dadosAtualizados["status"]        = novoStatus
                    dadosAtualizados["usuario_atual"] = novoOperador
                    listaCompleta[idxCompleto] = Pair(documentId, dadosAtualizados)
                }
                // Re-aplica filtro e notifica adapter
                aplicarFiltro(filtroStatusAtual, queryBuscaAtual)
                Toast.makeText(context, "Status atualizado!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // ─── Filtro local (status + texto) ──────────────────────────────────────
    fun aplicarFiltro(filtroStatus: String, query: String) {
        filtroStatusAtual = filtroStatus
        queryBuscaAtual   = query
        listaExibida.clear()
        val q = query.lowercase()
        listaCompleta.filter { (_, dados) ->
            val status        = dados["status"] as? String ?: ""
            val identificacao = dados["identificacao"] as? String ?: ""
            val marcaModelo   = dados["marca_modelo"]  as? String ?: ""
            val operador      = dados["usuario_atual"] as? String ?: ""
            val medicao       = dados["medicao_inicial"] as? String
                ?: dados["horimetro_inicial"] as? String ?: ""

            val passaStatus = filtroStatus == "Todos" || status == filtroStatus
            val passaBusca  = q.isEmpty() ||
                identificacao.lowercase().contains(q) ||
                marcaModelo.lowercase().contains(q)   ||
                operador.lowercase().contains(q)      ||
                medicao.lowercase().contains(q)
            passaStatus && passaBusca
        }.also { listaExibida.addAll(it) }
        notifyDataSetChanged()
    }

    // ─── Adicionar itens vindos da paginação ─────────────────────────────────
    fun adicionarItens(novosItens: List<Pair<String, Map<String, Any>>>) {
        listaCompleta.addAll(novosItens)
        aplicarFiltro(filtroStatusAtual, queryBuscaAtual)
    }
}
```

---

### 3D — Criar `res/layout/dialog_alterar_status.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:orientation="vertical"
    android:padding="24dp"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <TextView android:text="Novo status:"
        android:textSize="13sp" android:textColor="#666666"
        android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:layout_marginBottom="6dp"/>

    <Spinner android:id="@+id/sp_status_dialog"
        android:layout_width="match_parent" android:layout_height="wrap_content"
        android:background="@drawable/edit_text"
        android:padding="12dp" android:layout_marginBottom="16dp"/>

    <TextView android:text="Operador responsável:"
        android:textSize="13sp" android:textColor="#666666"
        android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:layout_marginBottom="6dp"/>

    <EditText android:id="@+id/et_operador_dialog"
        android:layout_width="match_parent" android:layout_height="wrap_content"
        android:hint="Nome do operador"
        android:inputType="textCapWords"
        android:background="@drawable/edit_text"
        android:padding="12dp"/>
</LinearLayout>
```

---

### 3E — `ListaFrota.kt` — Reescrever completamente

```kotlin
package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class ListaFrota : AppCompatActivity() {

    private lateinit var rvVeiculos: RecyclerView
    private lateinit var progressbarLista: ProgressBar
    private lateinit var tvListaVazia: TextView
    private lateinit var searchView: SearchView
    private lateinit var chipTodos: Button
    private lateinit var chipDisponivel: Button
    private lateinit var chipEmUso: Button
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: VeiculoAdapter

    private val listaVeiculos = mutableListOf<Pair<String, Map<String, Any>>>()
    private var lastDocument: DocumentSnapshot? = null
    private var isLoading = false
    private var todasPaginasCarregadas = false
    private var filtroStatusAtual = "Todos"
    private var queryBuscaAtual   = ""

    companion object { private const val PAGE_SIZE = 10L }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_frota)
        supportActionBar?.hide()
        db = FirebaseFirestore.getInstance()
        IniciarComponentes()
        configurarAdapter()
        configurarBusca()
        configurarFiltros()
        configurarPaginacao()
        carregarPagina()
    }

    private fun IniciarComponentes() {
        rvVeiculos      = findViewById(R.id.rv_veiculos)
        progressbarLista = findViewById(R.id.progressbar_lista)
        tvListaVazia    = findViewById(R.id.tv_lista_vazia)
        searchView      = findViewById(R.id.search_view_frota)
        chipTodos       = findViewById(R.id.chip_todos)
        chipDisponivel  = findViewById(R.id.chip_disponivel)
        chipEmUso       = findViewById(R.id.chip_em_uso)
    }

    private fun configurarAdapter() {
        val layoutManager = LinearLayoutManager(this)
        rvVeiculos.layoutManager = layoutManager
        adapter = VeiculoAdapter(listaVeiculos, db, this)
        rvVeiculos.adapter = adapter
    }

    private fun configurarBusca() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = true.also { aplicarFiltros(q ?: "") }
            override fun onQueryTextChange(q: String?) = true.also { aplicarFiltros(q ?: "") }
        })
    }

    private fun configurarFiltros() {
        fun atualizarChips(selecionado: Button) {
            listOf(chipTodos, chipDisponivel, chipEmUso).forEach {
                it.setBackgroundResource(R.drawable.card_nav)
                it.setTextColor(getColor(R.color.agro_text_primary))
            }
            selecionado.setBackgroundColor(getColor(R.color.agro_green))
            selecionado.setTextColor(getColor(R.color.white))
        }

        chipTodos.setOnClickListener {
            filtroStatusAtual = "Todos"
            atualizarChips(chipTodos)
            aplicarFiltros(queryBuscaAtual)
        }
        chipDisponivel.setOnClickListener {
            filtroStatusAtual = "Disponível"
            atualizarChips(chipDisponivel)
            aplicarFiltros(queryBuscaAtual)
        }
        chipEmUso.setOnClickListener {
            filtroStatusAtual = "Em Uso"
            atualizarChips(chipEmUso)
            aplicarFiltros(queryBuscaAtual)
        }
    }

    private fun aplicarFiltros(query: String) {
        queryBuscaAtual = query
        adapter.aplicarFiltro(filtroStatusAtual, query)
        tvListaVazia.visibility =
            if (adapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    private fun configurarPaginacao() {
        rvVeiculos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lm = rv.layoutManager as LinearLayoutManager
                if (!isLoading && !todasPaginasCarregadas &&
                    lm.findLastVisibleItemPosition() >= lm.itemCount - 2) {
                    carregarPagina()
                }
            }
        })
    }

    private fun carregarPagina() {
        if (isLoading || todasPaginasCarregadas) return
        isLoading = true
        progressbarLista.visibility = View.VISIBLE

        var query = db.collection("Veiculos").limit(PAGE_SIZE)
        lastDocument?.let { query = query.startAfter(it) }

        query.get()
            .addOnSuccessListener { snapshot ->
                isLoading = false
                progressbarLista.visibility = View.GONE

                if (snapshot.isEmpty && listaVeiculos.isEmpty()) {
                    tvListaVazia.visibility = View.VISIBLE; return@addOnSuccessListener
                }
                if (snapshot.documents.isEmpty()) {
                    todasPaginasCarregadas = true; return@addOnSuccessListener
                }

                lastDocument = snapshot.documents.last()
                if (snapshot.documents.size < PAGE_SIZE) todasPaginasCarregadas = true

                val novos = snapshot.documents.map { doc ->
                    Pair(doc.id, doc.data ?: emptyMap<String, Any>())
                }
                adapter.adicionarItens(novos)
            }
            .addOnFailureListener {
                isLoading = false
                progressbarLista.visibility = View.GONE
            }
    }
}
```

---

## BLOCO 4 — `DetalheVeiculo.kt` — Compatibilidade com novo modelo

Alterar em `buscarVeiculo()` a leitura do horímetro para suportar ambos os campos:

```kotlin
// Substituir a linha:
val horimetro = document.getString("horimetro_inicial") ?: "-"
// Por:
val medicao     = document.getString("medicao_inicial")
                  ?: document.getString("horimetro_inicial") ?: "-"
val tipoMedicao = document.getString("tipo_medicao") ?: "Horímetro"

// Substituir a linha:
tvDetHorimetro.text = "$horimetro h"
// Por:
tvDetHorimetro.text = "$medicao $tipoMedicao"
```

Também atualizar o label estático no `activity_detalhe_veiculo.xml`:
```xml
<!-- Trocar o texto do TextView de label de "Horímetro Inicial" por: -->
android:text="Medição"
```

---

## Regras de Execução

1. **Não renomear nenhum `android:id`** que já exista em arquivos `.kt` (`edit_email_login`, `edit_senha_login`, `bt_entrada`, `progressbar`, `text_tela_cadastro`, `edit_nome`, `edit_email`, `edit_senha`, `bt_cadastrar`, `textNomeUser`, `textEmailUser`, `bt_sair`, `rv_veiculos`, `progressbar_lista`, `tv_lista_vazia`, `spinner_tipo`, `edit_marca_modelo`, `edit_identificacao`, `bt_salvar_veiculo`, `progressbar_veiculo`, `spinner_status`, `edit_usuario_atual`, `bt_salvar_operacao`, `progressbar_atualizar`)
2. **Renomear** `edit_horimetro_inicial` → `edit_medicao_inicial` e atualizar a referência em `FormVeiculo.kt`
3. **Adicionar** `spinner_categoria` e `tv_label_medicao` em `activity_form_veiculo.xml`
4. **Criar** `dialog_alterar_status.xml` novo (não existe ainda)
5. **Busca no adapter é local** — filtra a lista em memória, sem novas queries Firestore
6. **Regra GLPI inviolável** — status "Em Manutenção" sempre exibe AlertDialog antes de salvar
7. **Não adicionar dependências** além das já declaradas no `build.gradle.kts`
8. **`AtualizarVeiculo.kt`** — não precisa de alterações neste ciclo
