# Управление изменениями с помощью Feature Flag

Репозиторий: https://github.com/asharykin/MIPT_SRE (ветка hw2-feature-flag)

## 1. Реализация

В приложение добавлен флаг new-greeting. По умолчанию он выключен (false), поэтому после запуска /message возвращает старое приветствие. Флаг хранится в памяти приложения в AtomicBoolean.

- GET /message возвращает hello, пока флаг выключен, и Hello! New greeting, когда включен
- GET /admin/feature?enabled=true включает флаг
- GET /admin/feature?enabled=false выключает флаг
- GET /admin/feature без параметра показывает текущее состояние (endpoint статуса), также состояние видно в поле newGreeting в ответе /message
- если enabled не true и не false, возвращается 400 и флаг не меняется

Админский endpoint нужен только для локального кластера: в kind.yaml порт 30080 проброшен только на 127.0.0.1, наружу он не выставлен.

## 2. Тесты и CI

Написано 8 тестов (JUnit, MockMvc). Они проверяют: флаг в начале выключен, после включения ответ /message меняется, после выключения возвращается старый, чтение статуса флаг не меняет, значение maybe даёт 400. Запуск:

mvn -f app/pom.xml clean test

Результат: Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS.

![Тесты](evidence/01-tests.png)

CI настроен в .github/workflows/ci.yml, запускается на push и pull request. Он запускает mvn -B test и собирает образ командой docker build --build-arg VERSION=\${{ github.sha }} -t hello-app:\${{ github.sha }} homework/hw2/app, то есть версия образа равна хешу коммита. Прогон успешный (коммит 9d1b0a4c866d39dc33fddcb3d02addfc57692b1e, 1 мин 6 с).

Ссылка на прогон: https://github.com/asharykin/MIPT_SRE/actions/runs/48150579363

![CI](evidence/05-ci-success.png)

## 3. Сборка и развёртывание

Команды из папки homework/hw2:

- kind create cluster --config kubernetes/cluster/kind.yaml
- docker build --build-arg VERSION=flag-v1 -t hello-app:flag-v1 app
- kind load docker-image hello-app:flag-v1 --name sre-lab
- kubectl apply -f kubernetes/app/
- kubectl rollout status deployment/greeting-api
- kubectl get pods
- kubectl port-forward service/greeting-api 8080:80

Pod в состоянии Running, готовность 1/1. Для readOnlyRootFilesystem в манифест добавлен emptyDir на /tmp. Скриншот ниже сделан до этого, поэтому имя Pod на нём другое.

![Развёртывание](evidence/02-successful_deployment.png)

## 4. Проверка переключения

Все запросы шли к одному Pod greeting-api-856794c599-j8d2h.

Флаг выключен: Invoke-RestMethod "http://localhost:8080/message". Ответ: message hello, newGreeting False, version flag-v1.

Включение: Invoke-RestMethod "http://localhost:8080/admin/feature?enabled=true". Ответ: enabled True.

Снова /message. Ответ: message Hello! New greeting, newGreeting True.

Выключение: Invoke-RestMethod "http://localhost:8080/admin/feature?enabled=false". Ответ: enabled False.

Снова /message. Ответ: message hello, newGreeting False.

Оба направления работают, перезапуск не нужен.

![Переключение](evidence/03-feature-flag-runtime-toggle.png)

## 5. Pod не перезапускался

UID Pod получал до и после переключений:

kubectl get pods -l app.kubernetes.io/name=greeting-api -o jsonpath='{.items[0].metadata.uid}'

До: 8a906ec5-695e-44c2-b710-99d8834b1081

После: 8a906ec5-695e-44c2-b710-99d8834b1081

Сравнение \$podBefore -eq \$podAfter вернуло True. UID одинаковый, значит Pod не пересоздавался.

![UID Pod](evidence/04-pod-uid-unchanged.png)

## 6. Вывод

При выпуске новой версии меняется образ: его нужно собрать, загрузить в кластер и обновить Deployment, после чего создаются новые Pod. Feature Flag меняет поведение уже выложенного кода, образ и Pod остаются теми же, нужен один HTTP-запрос (в проверке UID не изменился). То есть выкладка и включение функции это два отдельных действия: сначала код выкладывается с выключенным флагом, потом его включают, а при проблеме выключают без нового релиза.

Ограничения:

- флаг не заменяет выпуск версии, совсем новое поведение сначала надо выложить новой версией
- флаг в памяти одного процесса, после перезапуска Pod он снова выключен, а при нескольких репликах у каждой был бы свой флаг (поэтому реплика одна)
- у endpoint нет авторизации, он безопасен только из-за доступа с локальной машины