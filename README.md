Auto Loan Calculator 

Однострочное описание: калькулятор автокредита с REST API на Spring Boot.

О проекте
Что делает (аннуитетный расчёт кредита, график платежей)
  Зачем сделан (учебный проект — попрактиковаться в unit-тестах и Spring Boot)

Стек
 Java 21
 Maven
Spring Boot 3 (Web, Validation)
  JUnit 5, AssertJ, Mockito

Структура проекта
Кратко про слои: domain / dto / service / web — что за что отвечает

Как запустить
mvn spring-boot:run + на каком порту поднимается
Пример запроса
curl/пример JSON-запроса на /api/loans/calculate и пример ответа
Тесты
mvn test — что покрыто (доменные тесты, @WebMvcTest, @SpringBootTest)
