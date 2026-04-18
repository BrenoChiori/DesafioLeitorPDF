# 📄 Leitor e Separador de Boletos em PDF

## 📌 Sobre o projeto

Este projeto foi desenvolvido com o objetivo de resolver um desafio técnico:
**extrair e separar boletos contidos em um único arquivo PDF em múltiplos arquivos individuais.**

A aplicação realiza a leitura de um PDF contendo vários boletos agrupados e, com base na identificação do código **UC**, faz a separação automática de cada boleto em um novo arquivo PDF, mantendo o layout organizado e com espaçamento adequado.

---

## ⚙️ Tecnologias utilizadas

* Java
* Apache PDFBox

---

## 🚀 Como funciona

1. O sistema lê todos os arquivos PDF presentes na pasta:

```text
PDFBoletoOriginal/
```

2. Para cada arquivo:

   * Divide as páginas
   * Identifica os boletos com base no padrão do código **UC**
   * Calcula a posição de cada boleto no PDF
   * Recorta e ajusta o layout (com margens para melhor visualização)
   * Gera um novo PDF para cada boleto encontrado

3. Os arquivos gerados são salvos automaticamente na pasta:

```text
PDFBoletosSeparados/
```

---

## 📂 Estrutura do projeto

```text
LeitorPDF/
├── PDFBoletoOriginal/        # 📥 Coloque aqui os PDFs originais
├── PDFBoletosSeparados/      # 📤 PDFs gerados automaticamente
├── src/
```

---

## ▶️ Como executar

1. Coloque o arquivo PDF desejado dentro da pasta:

```text
PDFBoletoOriginal/
```

2. Execute a aplicação Java

3. Após a execução, os boletos serão gerados automaticamente na pasta:

```text
PDFBoletosSeparados/
```

---

## 📌 Observações

* O sistema processa automaticamente **todos os PDFs presentes na pasta de entrada**
* Não é necessário alterar o código para novos arquivos
* O layout dos boletos é ajustado para evitar cortes indesejados
