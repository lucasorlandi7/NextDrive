# Next Drive: sistema *web* para gestão de locação de veículos

> Versão em Markdown do artigo entregue. O arquivo no modelo de artigo da Unoesc está em [`Artigo-Next-Drive.pdf`](Artigo-Next-Drive.pdf) e [`Artigo-Next-Drive.docx`](Artigo-Next-Drive.docx).

Lucas Orlandi[^1]  
Samuel Gralow[^2]  
Diogo Rodrigo Nielsson[^3]  
Felipe Kremer[^4]  
Franciele Carla Petry[^5]  
Otilia Donato Barbosa[^6]  
Roberson Junior Fernandes Alves[^7]

## Resumo

Em uma locadora de veículos, erros como entregar um carro já alugado ou aceitar cliente com a habilitação vencida acontecem quando as regras ficam só nas telas. Este artigo apresenta o Next Drive, sistema *web* de locação feito para três disciplinas do curso de Ciência da Computação da Unoesc, e tem como objetivo verificar se essas regras podem ficar no próprio banco de dados. A equipe modelou o sistema em UML, normalizou um banco PostgreSQL, colocou as validações em gatilhos (*triggers*) e implementou a aplicação em Java. Os testes mostram que as validações do aluguel valem para qualquer forma de acesso, mas a devolução pela tela repete no Java o cálculo que o banco já faz.

Palavras-chave: Locação de veículos. Banco de dados. Java. PostgreSQL. UML.

## 1 INTRODUÇÃO

O setor de locação de veículos cresce no Brasil. Segundo o anuário da Associação Brasileira das Locadoras de Automóveis (ABLA), divulgado por Souza (2026), o país tinha 37.047 locadoras ativas em 2025, 17,7% a mais que no ano anterior, e uma frota de 1,7 milhão de veículos para locação. Cada empresa precisa saber quais carros estão disponíveis, com quem está cada carro e quanto cobrar na devolução. Quando as regras ficam espalhadas pelas telas, acontecem erros como entregar o mesmo carro a dois clientes ou alugar para alguém com a Carteira Nacional de Habilitação (CNH) vencida.

A literatura oferece dois caminhos para essas regras. Elmasri e Navathe (2019) mostram que as restrições declaradas no banco valem para qualquer programa que o acesse, e Fowler (2006) lembra que levar regras para o banco prende a aplicação ao sistema gerenciador escolhido. Trabalhos sobre locadoras, como os de Silveira *et al.* (2016) e de Coutinho e Bertoldo (2017), descrevem as funcionalidades, mas seus resumos não dizem em que camada ficam as regras.

Este artigo descreve o Next Drive, sistema *web* usado pelos funcionários da locadora para cadastrar clientes e carros e registrar aluguéis, devoluções e pagamentos. O objetivo foi construir o processo de locação e verificar se as validações principais podem ficar no próprio banco, para que valham também para quem acessa os dados por SQL. A seção 5 discute até onde isso foi cumprido. Os *scripts*, os diagramas e as telas completas estão no repositório do projeto (https://github.com/lucasorlandi7/NextDrive).

## 2 FUNDAMENTAÇÃO TEÓRICA

Elmasri e Navathe (2019) tratam a normalização como a decomposição das tabelas com base nas dependências funcionais, até formas normais como a terceira (3FN), na qual nenhum atributo fora da chave depende de outro atributo que também não é chave. Os autores apresentam as restrições de integridade (chave primária, chave estrangeira, unicidade e verificação de domínio) como o meio de o sistema gerenciador de banco de dados (SGBD) recusar dados inválidos, seja qual for o programa que tenta gravá-los, e descrevem os gatilhos, que executam ações automáticas quando os dados mudam. No PostgreSQL, essa lógica é escrita em PL/pgSQL, o acesso é controlado por papéis (*roles*) e pelo comando `GRANT`, e a cópia de segurança usa `pg_dump` e `pg_restore` (PostgreSQL Global Development Group, 2023).

Sommerville (2019) chama de requisitos funcionais os serviços que o sistema deve oferecer, e de não funcionais as restrições sobre esses serviços ou sobre o sistema como um todo. Fowler (2005) apresenta os diagramas da UML usados aqui: casos de uso, classes, sequência, atividades e estados. No planejamento, Ahmad, Markkula e Oivo (2013), em revisão sistemática sobre Kanban no desenvolvimento de software, descrevem o quadro como forma de deixar o trabalho visível e limitar o que fica em andamento. Deitel e Deitel (2017) explicam o encapsulamento, a herança e o polimorfismo usados no código e o acesso a banco pela interface JDBC, em que os comandos preparados (`PreparedStatement`) separam o SQL dos dados digitados.

## 3 MATERIAIS E MÉTODOS

O sistema foi escrito em Java 17 com o *framework* Spring Boot 3.3 e acessa o PostgreSQL 16 por JDBC, sem mapeamento objeto-relacional, para que o SQL fique visível no código. As telas usam HTML, CSS e JavaScript, com Bootstrap e jQuery. Os testes de unidade usam o JUnit 4.13, declarado direto no `pom.xml`; o projeto não inclui o `spring-boot-starter-test`, que traria o JUnit 5.

A equipe combinava as tarefas e os prazos em um grupo de WhatsApp, sem papéis fixos e sem um plano escrito. Houve dois incrementos. O primeiro gerou uma versão completa, que entrou no repositório em um único *commit* em 10 de novembro de 2026. O segundo começou em 22 de novembro, quando a equipe tirou dessa versão as várias lojas, os funcionários, os clientes pessoa jurídica, as multas e a caução, e manteve o núcleo da locação. Por isso, o histórico mostra o segundo incremento, mas não a construção do primeiro.

O quadro Kanban no GitHub Projects, com as colunas “A fazer”, “Fazendo” e “Feito”, só foi criado na reta final, e as tarefas já prontas foram lançadas direto em “Feito”. Essa parte do quadro registra o que foi feito, e não um plano; só a revisão do artigo, o ensaio da apresentação e a autoavaliação passaram por ele antes de serem feitas. Dos 128 *commits* registrados até 29 de novembro, 114 saíram nas duas últimas semanas.

Lucas Orlandi ficou com a aplicação Java, os *scripts* SQL, os testes e os diagramas de casos de uso e de estados; Diogo Rodrigo Nielsson, com o modelo relacional, o dicionário de dados, as políticas de acesso, a cópia de segurança, os relatórios, os diagramas de classes, sequência e atividades, o artigo e as telas; Samuel Gralow, com o README; e Felipe Kremer, com o registro do quadro Kanban no README. Na redação e na formatação deste artigo, a equipe usou o assistente de inteligência artificial Claude (Anthropic, 2026), a partir do material do repositório; os números citados foram conferidos no repositório e na execução dos testes.

## 4 RESULTADOS

Os resultados seguem a ordem do desenvolvimento: requisitos, banco de dados, modelagem UML, aplicação, testes e telas.

### 4.1 MODELO DE NEGÓCIO E REQUISITOS

No cadastro, o funcionário registra clientes, com CPF e validade da CNH, e carros, cada um de uma categoria que define o valor da diária. No aluguel, escolhe um carro disponível, o cliente e as datas; o sistema confere a disponibilidade e a CNH, grava a reserva e a locação e marca o carro como locado. Na devolução, o sistema recebe a data e a quilometragem de chegada e calcula o valor final: as diárias usadas, no mínimo uma, mais 30% da diária por dia de atraso. O pagamento é por cartão ou Pix, e a locação fica paga quando o total cobre o valor final. Um carro também pode ir para manutenção.

O usuário da aplicação é o Administrador; no banco, há ainda os perfis de atendente e de gerente. A lista do README tem 22 requisitos funcionais e 10 não funcionais, mas nem todos descrevem o produto: RF18 a RF22 pedem diagramas UML, que são artefatos do projeto, e RF01 (índices) e RF17 (perfis e cópia de segurança) são não funcionais. Entre os não funcionais, JavaDoc, Git e GitHub Projects são exigências da disciplina, e não do sistema. O Quadro 1 mostra os requisitos funcionais do produto e onde foram atendidos.

Quadro 1: Requisitos funcionais do produto e onde foram atendidos

| Requisito | Descrição | Onde foi atendido |
|---|---|---|
| RF02 | Acesso com usuário e senha | Tela de *login* |
| RF03 e RF04 | Cadastro de clientes e de carros | Telas Clientes e Carros |
| RF05 e RF13 | Carros disponíveis e relatórios por visões | Visões e relatórios R01 a R07 |
| RF06 e RF11 | Aluguel e manutenção de carros | Telas Alugar e Carros |
| RF07 | Cancelamento de reserva com justificativa | Procedimento, sem tela |
| RF08 e RF09 | Devolução e cálculo do valor final | Tela Locações; cálculo no Java e no SQL |
| RF10 e RF12 | Pagamento e lista de locações | Tela Locações |
| RF14 a RF16 | Regras de locação, de CNH e de auditoria | Gatilhos do Quadro 3 |

Fonte: Os autores.

Os requisitos RF14 a RF16, atendidos por gatilhos, são detalhados na seção 4.3.

### 4.2 MODELO RELACIONAL E DICIONÁRIO DE DADOS

O Diagrama 1 mostra as sete tabelas. A reserva aponta para uma categoria, e a locação, para o veículo retirado; como `reserva_id` é único em `locacao`, cada reserva gera no máximo uma locação. Nada no banco garante que o carro entregue seja da categoria reservada: pela tela isso vale, porque a reserva é gravada com a categoria do carro escolhido, mas uma locação inserida por SQL poderia usar outro carro.

Diagrama 1: Modelo relacional do banco de dados

![Diagrama 1: Modelo relacional do banco de dados](uml/diagrama-relacional.jpeg)

Fonte: Os autores.

O modelo está na 3FN: as colunas são atômicas, as chaves primárias são simples e não há dependência transitiva, porque o nome e a diária ficam só em `categoria` e o cliente da locação vem da reserva. Três dados derivados ficaram gravados de propósito. O valor final fica na locação para não mudar se a diária for reajustada; a situação PAGA da locação poderia sair da soma dos pagamentos, e a situação LOCADO do veículo, de uma locação aberta. Elas evitam recalcular essas condições em toda consulta, mas precisam ser mantidas em sincronia pelo registro do pagamento, pelo aluguel e pelo gatilho `trg_liberar_veiculo`.

Os dois tipos de pagamento ficam em uma tabela só. A restrição `ck_pagamento_tipo` exige a bandeira no cartão e o código da transação no Pix, mas não impede que um cartão tenha também um código de Pix. A tabela `auditoria_pagamento` não tem chave estrangeira, para guardar o histórico mesmo depois que um pagamento é excluído. O Quadro 2 resume o dicionário de dados: os campos marcados como opcionais aceitam nulo, e os demais são `NOT NULL`.

Quadro 2: Dicionário de dados resumido

| Tabela | Campos, tipos e regras |
|---|---|
| categoria | id SERIAL (PK); nome VARCHAR(60), único; valor_diaria NUMERIC(10,2), maior que zero |
| cliente | id SERIAL (PK); nome VARCHAR(120); cpf VARCHAR(11), único; email VARCHAR(120), único; telefone VARCHAR(20), opcional; cnh_numero VARCHAR(11); cnh_validade DATE |
| veiculo | id SERIAL (PK); placa VARCHAR(8), única; modelo VARCHAR(60); ano INTEGER, de 1990 a 2100; quilometragem INTEGER, não negativa; status VARCHAR(12): DISPONIVEL, LOCADO ou MANUTENCAO; categoria_id (FK) |
| reserva | id SERIAL (PK); cliente_id (FK); categoria_id (FK); data_retirada_prevista DATE; data_devolucao_prevista DATE, posterior à retirada; status VARCHAR(10): ATIVA, CANCELADA ou EFETIVADA; justificativa_cancelamento VARCHAR(200), opcional |
| locacao | id SERIAL (PK); reserva_id (FK), único; veiculo_id (FK); data_retirada DATE; data_devolucao_real DATE, opcional; km_saida INTEGER; km_chegada INTEGER, opcional; valor_final NUMERIC(10,2), opcional; status VARCHAR(10): ABERTA, ENCERRADA ou PAGA |
| pagamento | id SERIAL (PK); locacao_id (FK); tipo VARCHAR(6): CARTAO ou PIX; valor NUMERIC(10,2), maior que zero; data_pagamento TIMESTAMP; bandeira VARCHAR(20), opcional, exigida no cartão; txid VARCHAR(35), opcional, exigido no Pix |
| auditoria_pagamento | id SERIAL (PK); pagamento_id INTEGER, sem FK; operacao VARCHAR(6): INSERT, UPDATE ou DELETE; valor_antigo NUMERIC(10,2), opcional; valor_novo NUMERIC(10,2), opcional; usuario VARCHAR(60); data_hora TIMESTAMP |

Fonte: Os autores.

As situações usam `CHECK`, que aceita só os valores previstos, e os valores em dinheiro usam `NUMERIC(10,2)`. O dicionário completo, com a regra de cada campo, está em `docs/dicionario-de-dados.md` no repositório.

### 4.3 SCRIPTS, CONSULTAS E REGRAS DO BANCO

Os onze *scripts* da pasta `sql` rodam em sequência: criação do banco, tabelas, cinco índices, três visões, dados de exemplo, sete consultas de relatório, gatilhos, procedimentos, perfis de acesso, cópia de segurança e testes. O grupo do atendente consulta, cadastra e altera clientes, reservas, locações e pagamentos, mas não exclui nada nem vê a auditoria; o do gerente também administra categorias e carros, exclui cadastros e consulta a auditoria e o faturamento. A cópia é gerada com `pg_dump` e restaurada com `pg_restore` em um banco novo.

As regras que envolvem mais de uma tabela ficaram em gatilhos, porque um `CHECK` só enxerga a linha que está sendo gravada, e os cálculos e as operações de mais de um passo ficaram em funções e procedimentos. O Quadro 3 lista esses objetos e mostra quais deles entram em ação quando o sistema é usado pelas telas.

Quadro 3: Gatilhos, função e procedimentos do banco

| Objeto | Tipo | O que faz | Pela tela |
|---|---|---|---|
| trg_validar_locacao | Gatilho | Recusa carro indisponível ou já alugado | Sim |
| trg_validar_cnh | Gatilho | Recusa reserva se a CNH vence antes | Sim |
| trg_liberar_veiculo | Gatilho | Devolve o carro à frota no encerramento | Sim |
| trg_auditar_pagamento | Gatilho | Registra cada operação em pagamentos | Sim |
| fn_valor_final | Função | Diárias mais 30% da diária por dia de atraso | Não |
| sp_devolver_veiculo | Procedimento | Confere quilometragem e data e encerra | Não |
| sp_cancelar_reserva | Procedimento | Cancela reserva ativa com justificativa | Não |

Fonte: Os autores.

Os sete relatórios mostram a frota por categoria, os carros disponíveis, as locações abertas, o faturamento por categoria, o gasto por cliente, os recebimentos por forma de pagamento e o saldo devedor. O Quadro 4 traz a consulta do saldo devedor (R07), que soma os pagamentos de cada locação devolvida e subtrai do valor final.

Quadro 4: Consulta do relatório R07, saldo devedor das locações devolvidas

```sql
SELECT l.id AS locacao, cl.nome AS cliente, l.valor_final,
       COALESCE(SUM(p.valor), 0) AS pago,
       l.valor_final - COALESCE(SUM(p.valor), 0) AS saldo
FROM locacao l
JOIN reserva r      ON r.id = l.reserva_id
JOIN cliente cl     ON cl.id = r.cliente_id
LEFT JOIN pagamento p ON p.locacao_id = l.id
WHERE l.status IN ('ENCERRADA', 'PAGA')
GROUP BY l.id, cl.nome, l.valor_final
ORDER BY saldo DESC;
```

Fonte: Os autores.

Os outros relatórios seguem o mesmo padrão, com junções pelas chaves estrangeiras ou pelas visões, e estão no *script* `06_consultas_relatorios.sql`.

### 4.4 MODELAGEM UML

O diagrama de classes (Diagrama 2) segue as tabelas do banco. `Pagamento` é abstrata, com as subclasses `PagamentoCartao` e `PagamentoPix`, e as situações de veículo, reserva e locação são enumerações com os mesmos valores dos `CHECK`.

Diagrama 2: Classes do pacote model

![Diagrama 2: Classes do pacote model](uml/diagrama-de-classe.jpeg)

Fonte: Os autores.

No diagrama de casos de uso (Diagrama 3), o Administrador faz *login*, mantém clientes e carros, envia carros para manutenção, aluga, devolve e consulta as locações. O aluguel inclui a validação da CNH, e a devolução inclui o cálculo do valor final e o pagamento, que se especializa em cartão e Pix.

Diagrama 3: Casos de uso

![Diagrama 3: Casos de uso](uml/casos-de-uso.jpg)

Fonte: Os autores.

Os diagramas de sequência do aluguel e da devolução mostram em que passo cada gatilho entra em ação, e os de estados da reserva, do veículo e da locação mostram, por exemplo, que um carro só vai para manutenção quando está disponível. Esses diagramas e o de atividades estão na pasta `docs/uml` do repositório.

### 4.5 IMPLEMENTAÇÃO EM JAVA

Fora a classe que inicia a aplicação, o código tem três pacotes: `model`, com as classes de domínio; `dao`, com o acesso ao banco; e `controller`, com as rotas HTTP. Os atributos são privados, e cada regra fica na classe a que pertence, como a validade da CNH em `Cliente` e o cálculo do valor em `Locacao`. `PagamentoCartao` e `PagamentoPix` implementam `getTipo()` e `descrever()` cada uma do seu jeito, e o controlador trata qualquer pagamento da mesma forma. As classes e os métodos com regra de negócio ou acesso ao banco têm JavaDoc.

Todas as consultas usam `PreparedStatement` com parâmetros, o que impede injeção de SQL. O aluguel grava a reserva, a locação e a mudança do carro em uma única transação. A devolução não tem essa garantia: a aplicação encerra a locação e registra o pagamento em duas operações, e, se a segunda falhar, a tela avisa que o carro foi devolvido sem pagamento.

### 4.6 TESTES

O *script* `11_testes_regras.sql` executa 13 testes em uma transação que é desfeita no final. Como usam as tabelas e os gatilhos reais, funcionam como testes de integração do banco: confirmam, por exemplo, que o banco recusa reserva com CNH vencida e aluguel de carro em manutenção ou já alugado, e que cinco dias com dois de atraso custam R$ 672,00. Os 13 passaram em 30 de novembro de 2026, assim como os 9 testes de unidade da classe `NextDriveTest`. Não há testes de integração entre a aplicação e o banco. A cópia de segurança foi restaurada em um banco novo, com as mesmas contagens de registros, gatilhos, visões, funções e índices.

### 4.7 TELAS DO SISTEMA

O sistema tem seis telas: *login*, menu, clientes, carros, aluguel e locações. A Figura 1 mostra a lista de locações depois da devolução do Toyota Corolla X de Marcos Almeida, paga com Pix: três diárias de R$ 380,00, sem atraso, somam R$ 1.140,00, e a locação passou para PAGA.

Figura 1: Lista de locações após a devolução com pagamento

![Figura 1: Lista de locações após a devolução com pagamento](telas/07-devolucao.png)

Fonte: Os autores.

A mensagem do topo mostra o valor com ponto (“R$ 1140.00”), porque usa o formato padrão do Java, enquanto a tabela usa vírgula. As outras telas estão na pasta `docs/telas` do repositório.

## 5 DISCUSSÃO

A escolha de pôr as validações no banco se justifica porque a aplicação não é o único caminho até os dados: os perfis de atendente e de gerente existem para acesso direto, e os *scripts* de carga e de teste também gravam dados. Uma validação só no controlador Java não protegeria esses caminhos. O custo é o apontado por Fowler (2006): os gatilhos e procedimentos prendem o sistema ao PostgreSQL.

A decisão foi cumprida em parte. As validações do aluguel valem para qualquer acesso, e toda operação em pagamentos fica registrada na auditoria, que só registra e não impede alterações. Na devolução, a regra ficou duplicada: a conferência da quilometragem e da data está em `sp_devolver_veiculo`, mas a aplicação não chama o procedimento e calcula o valor em `calcularValorFinal()`, que repete a fórmula de `fn_valor_final`. Uma mudança na multa precisa ser feita em dois lugares, e um `UPDATE` direto pode gravar quilometragem menor que a de saída.

Há outras limitações. O *login* usa usuário e senha fixos, as rotas não exigem autenticação, a senha do banco está no código e, pela tela, só é possível pagar o valor integral; reservas antecipadas, cancelamentos e pagamentos parciais só podem ser feitos no banco.

## 6 CONCLUSÃO

O Next Drive registra a locação desde o cadastro do cliente e usa o que foi pedido nas três disciplinas. Manter as regras no banco funcionou para as validações do aluguel, mas não para a devolução, em que a aplicação repete a regra em vez de usar o procedimento.

A equipe aprendeu na prática que as transações evitam dados gravados pela metade e que a normalização muda decisões concretas, como não repetir o cliente na locação. No planejamento, sem papéis definidos e sem quadro desde o início, o trabalho se concentrou nas últimas semanas, e o Kanban serviu mais para registrar do que para planejar. Para versões futuras, ficam a chamada dos procedimentos pela aplicação, a restrição `CHECK (km_chegada >= km_saida)`, uma transação única para devolução e pagamento, testes de integração e *login* com senhas criptografadas.

## *Next Drive: a web system for vehicle rental management*

### *Abstract*

*In a car rental company, errors such as handing over a car that is already rented or accepting a customer with an expired driver's license happen when the rules live only in the screens. This article presents Next Drive, a web rental system built for three courses of the Computer Science program at Unoesc, and aims to check whether these rules can live in the database itself. The team modeled the system in UML, normalized a PostgreSQL database, placed the checks in triggers and implemented the application in Java. The tests show that the rental checks hold for any form of access, but the return screen repeats in Java the calculation that the database already performs.*

*Keywords: Vehicle rental. Database. Java. PostgreSQL. UML.*

## REFERÊNCIAS

AHMAD, Muhammad Ovais; MARKKULA, Jouni; OIVO, Markku. Kanban in software development: a systematic literature review. *In*: EUROMICRO CONFERENCE ON SOFTWARE ENGINEERING AND ADVANCED APPLICATIONS, 39., 2013, Santander. **Proceedings** [...]. [S. l.]: IEEE, 2013. p. 9-16.

ANTHROPIC. **Claude**. [S. l.]: Anthropic, 2026. Assistente de inteligência artificial. Disponível em: https://claude.ai. Acesso em: 30 nov. 2026.

COUTINHO, Diana Gomes; BERTOLDO, Thais Cristina. **Sistema para gerenciamento de locadoras de veículos**. 2017. 74 f. Trabalho de Conclusão de Curso (Graduação) – Universidade Tecnológica Federal do Paraná, Pato Branco, 2017. Disponível em: http://repositorio.utfpr.edu.br/jspui/handle/1/15510. Acesso em: 30 nov. 2026.

DEITEL, Paul; DEITEL, Harvey. **Java**: como programar. 10. ed. São Paulo: Pearson Education do Brasil, 2017.

ELMASRI, Ramez; NAVATHE, Shamkant B. **Sistemas de banco de dados**. 7. ed. São Paulo: Pearson Education do Brasil, 2019.

FOWLER, Martin. **UML essencial**: um breve guia para a linguagem-padrão de modelagem de objetos. 3. ed. Porto Alegre: Bookman, 2005.

FOWLER, Martin. **Padrões de arquitetura de aplicações corporativas**. Porto Alegre: Bookman, 2006.

POSTGRESQL GLOBAL DEVELOPMENT GROUP. **PostgreSQL 16 documentation**. [S. l.], 2023. Disponível em: https://www.postgresql.org/docs/16/. Acesso em: 29 nov. 2026.

SILVEIRA, Melissa Heringer *et al.* Apresentação do sistema de locação de veículos CarLuga. **Revista Univap**, São José dos Campos, v. 22, n. 40, ed. especial, 2016. DOI: 10.18066/revistaunivap.v22i40.492.

SOMMERVILLE, Ian. **Engenharia de software**. 10. ed. São Paulo: Pearson Education do Brasil, 2019.

SOUZA, Andre. Locadoras compram 628 mil veículos e respondem por 24,6% das vendas no país. **Correio da Manhã**, Rio de Janeiro, 23 mar. 2026. Disponível em: https://www.correiodamanha.com.br/economia/2026/03/270453-locadoras-compram-628-mil-veiculos-e-respondem-por-246-das-vendas-no-pais.html. Acesso em: 30 nov. 2026.

[^1]: Discente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC. E-mail: lucasorlandi964@gmail.com.
[^2]: Discente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC. E-mail: gralowsamuel2006@gmail.com.
[^3]: Discente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC. E-mail: diogonielsson06@gmail.com.
[^4]: Discente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC. E-mail: ffelippe.kremer@gmail.com.
[^5]: Docente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC.
[^6]: Docente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC.
[^7]: Docente do Curso de Ciência da Computação, Unoesc, Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste, SC.
