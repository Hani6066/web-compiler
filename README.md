# Web Compiler — Lexer & Parser for Spring Boot + Thymeleaf + HTML + CSS

محلّل لغوي ونحوي (Lexer & Parser) لتطبيقات الويب المبنية بـ **Java / Spring Boot** مع محرك القوالب **Thymeleaf** و **HTML / CSS**،
يبني **شجرة القواعد المجردة (AST)** و **جدول الرموز (Symbol Table)** ويجري فحوصات دلالية بين اللغات.

---

## 1. فتح المشروع في IntelliJ IDEA

1. فك ضغط الملف `WebCompiler.zip`.
2. في IntelliJ: **File → Open** واختر مجلد `WebCompiler` (أو ملف `pom.xml`) → **Open as Project**.
3. انتظر حتى ينتهي Maven من تحميل المكتبات (يحتاج إنترنت أول مرة).
4. **مهم:** ولّد كود الـ Lexer/Parser من القواعد:
   افتح نافذة **Maven** (يمين الشاشة) → `web-compiler` → **Lifecycle → compile** (دبل كليك).
   أو كليك يمين على `pom.xml` → **Maven → Generate Sources and Update Folders**.
5. افتح `src/main/java/com/compiler/Main.java` واضغط ▶ **Run**.

> المتطلبات: JDK 17 أو أحدث. (File → Project Structure → SDK)
>
> اختياري: ثبّت إضافة **ANTLR v4** من Settings → Plugins لتلوين ملفات `.g4`
> ورؤية شجرة الـ Parse Tree (كليك يمين على أي قاعدة → *Test Rule*).

النتيجة تظهر في الـ Console وتُحفظ أيضاً في `output/analysis-report.txt`.
لتحليل مجلد آخر: Run → Edit Configurations → Program arguments → اكتب مسار المجلد.

---

## 2. هيكل المشروع

```
src/main/antlr4/com/compiler/          ← القواعد (Grammars)
 ├─ java/       JavaLexer.g4       JavaParser.g4        (Java + Spring Boot annotations)
 ├─ html/       HTMLLexer.g4       HTMLParser.g4        (HTML + سمات th:*)
 ├─ thymeleaf/  ThymeleafLexer.g4  ThymeleafParser.g4   (${} *{} #{} @{} ~{} |..|)
 └─ css/        CSSLexer.g4        CSSParser.g4         (CSS3)

src/main/java/com/compiler/
 ├─ Main.java                 نقطة البداية
 ├─ ast/                      أصناف شجرة AST لكل لغة + ASTPrinter
 │   ├─ java/  (JClassDecl, JMethodDecl, JIf, JMethodCall ...)
 │   ├─ html/  (HElement, HAttribute, HText, HStyle ...)
 │   ├─ thymeleaf/ (TVariableExpr, TLinkExpr, TEach ...)
 │   └─ css/   (CRuleSet, CSelector, CDeclaration ...)
 ├─ builder/                  تحويل Parse Tree → AST (Visitors)
 ├─ symbol/                   جدول الرموز: Symbol, SymbolKind, Scope, SymbolTable
 └─ semantic/                 الفحوصات الدلالية وتقرير الأخطاء

src/main/resources/samples/   ملفات الاختبار (Controller + Entity + Templates + CSS)
```

---

## 3. مراحل العمل (Pipeline)

```
source code ─► LEXER ─► tokens ─► PARSER ─► parse tree ─► AST Builder ─► AST
                                                                         │
                         Diagnostics ◄─ Semantic checks ◄─ Symbol Table ◄┘
```

| المرحلة | ماذا تفعل |
|---|---|
| **Lexer** | يقسم النص إلى Tokens (كلمات محجوزة، معرفات، أرقام، رموز). لغة HTML تستخدم **Lexer Modes** (نص / داخل الوسم / style / script)، و Thymeleaf تستخدم Modes لمعالجة `|Hello ${name}|`. |
| **Parser** | يتحقق من القواعد النحوية ويبني Parse Tree. |
| **AST** | يحذف التفاصيل غير المهمة (أقواس، فواصل) ويحتفظ بالمعنى فقط. قيم `th:*` تُحلَّل بمحلل Thymeleaf، ومحتوى `<style>` يُحلَّل بمحلل CSS. |
| **Symbol Table** | جدول بكل الرموز (اسم، نوع الرمز، النوع، النطاق Scope، السطر) مع شجرة نطاقات متداخلة. |
| **Semantic** | فحوصات داخل كل لغة وبين اللغات. |

### الفحوصات الدلالية المنفّذة
- **Java:** تكرار class / field / method / متغير محلي، متغير غير معرّف، تكرار Route، متغير `{id}` في المسار بدون `@PathVariable` مطابق.
- **Thymeleaf:** `${x}` غير موجود في الـ Model ولا في `th:each`/`th:with`، استخدام `*{...}` خارج `th:object`، تكرار `id`.
- **بين اللغات:** Controller يرجع View غير موجود، `redirect:` لمسار غير موجود، رابط `@{...}` لا يطابق أي Route، Fragment غير معرّف، Class مستخدم في HTML وغير معرّف في CSS، Class في CSS غير مستخدم، `var(--x)` غير معرّف، Model attribute غير مستخدم.

> ملفات الاختبار تحتوي أخطاء مقصودة لإظهار عمل الفحوصات (موضّحة بتعليقات).
