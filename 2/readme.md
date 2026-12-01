# Комп'ютерний практикум 2. Об'єктно-орієнтований підхід до побудови імітаційних моделей дискретно-подійних систем

## Проста модель обслуговування

Модель `CREATE(2.0) -> PROCESS(1.0, maxQ = 5)`, час 1000. `Model.simulate()` просуває час за принципом найближчої події: на кожному кроці знаходиться елемент з мінімальним `tnext`, час просувається до нього, викликається `outAct()`. `CREATE.outAct()` генерує наступну вимогу і передає її до `PROCESS.inAct()`, де вона або займає пристрій, або стає в чергу, або отримує відмову.

Поле `state` показує кількість зайнятих каналів, `quantity` показує скільки вимог пройшло через елемент, `tnext` показує час наступної події для цього елемента.

```
It's time for event in CREATE, time = 0.0
CREATE state = 0 quantity = 1 tnext = 1.5374959662011576
PROCESS state = 1 quantity = 0 tnext = 2.701076451244004
failure = 0

It's time for event in CREATE, time = 1.5374959662011576
CREATE state = 0 quantity = 2 tnext = 4.96120793177672
PROCESS state = 1 quantity = 0 tnext = 2.701076451244004
failure = 0

It's time for event in PROCESS, time = 2.701076451244004
CREATE state = 0 quantity = 2 tnext = 4.96120793177672
PROCESS state = 1 quantity = 1 tnext = 3.931915088332141
failure = 0

It's time for event in PROCESS, time = 3.931915088332141
CREATE state = 0 quantity = 2 tnext = 4.96120793177672
PROCESS state = 0 quantity = 2 tnext = 1.7976931348623157E308
failure = 0
```

## Середнє завантаження пристрою

До `Process.doStatistics()` додано `meanLoad += super.getState() * delta`. У `Model.printResult()` виводиться `mean load = meanLoad / (tcurr * numDevices)`.

```
-------------RESULTS-------------
CREATE quantity = 528
PROCESS quantity = 523
mean length of queue = 0.5426674772455018
failure probability = 0.007590132827324478
mean load = 0.5262560028460852
```

Пристрій зайнятий 52% часу моделювання. Навантаження менше 1 підтверджує стабільну роботу черги при `dCreate = 2.0 > dProcess = 1.0`.

## Ланцюг обслуговування

Модель `CREATE(1.0) -> PROCESS1(0.5) -> PROCESS2(0.5) -> PROCESS3(0.5) -> DESPOSE`, час 1000.

Додано клас `Despose`: `tnext = MAX_VALUE` виключає його з вибору мінімуму в `Model.simulate()`, тому він ніколи не ініціює подію самостійно. `inAct()` рахує вимоги через `super.outAct()`. В `Process.outAct()` після завершення обслуговування вимога передається до наступного елемента через `selectNext().inAct()`: без цього ланцюг не працює, бо оригінальний `outAct()` лише збільшує лічильник.

```
-------------RESULTS-------------
CREATE quantity = 943
PROCESS1 quantity = 933
mean length of queue = 0.343078447125611
failure probability = 0.008501594048884165
mean load = 0.4653483251004781
PROCESS2 quantity = 930
mean length of queue = 0.43741355891480577
failure probability = 0.0010741138560687433
mean load = 0.48907255707209835
PROCESS3 quantity = 924
mean length of queue = 0.3561273834718634
failure probability = 0.004310344827586207
mean load = 0.4662816759965899
DESPOSE quantity = 924
```

Всі три пристрої завантажені рівномірно на ~47%, ймовірності відмов малі.

## Верифікація моделі

Ланцюг з попереднього завдання запускається з різними параметрами. Перевіряється, що зі зменшенням `dCreate` або збільшенням `dProcess` навантаження зростає, черга збільшується, відмови з'являються. Обмеження `maxQ = 1` має збільшити відмови при тому ж навантаженні.

| dCreate | dProcess | maxQ | PROCESS1 mean load | PROCESS1 failure prob |
| ------- | -------- | ---- | ------------------ | --------------------- |
| 1.0     | 0.3      | 10   | 0.319              | 0.000                 |
| 1.0     | 0.8      | 10   | 0.804              | 0.017                 |
| 0.5     | 0.8      | 10   | 0.998              | 0.369                 |
| 1.0     | 0.8      | 1    | 0.581              | 0.277                 |

```
dCreate = 1.0, dProcess = 0.3, maxQ = 10
-------------RESULTS-------------
CREATE quantity = 1013
PROCESS1 quantity = 1012
mean length of queue = 0.15584234336662053
failure probability = 0.0
mean load = 0.3189793066292273
PROCESS2 quantity = 1012
mean length of queue = 0.1384595739064234
failure probability = 0.0
mean load = 0.3093726422584649
PROCESS3 quantity = 1012
mean length of queue = 0.12283632427227684
failure probability = 0.0
mean load = 0.28665052713177097
DESPOSE quantity = 1012
```

Мале навантаження (dProcess / dCreate = 0.3). Усі 1012 вимог пройшли без втрат, навантаження 0.32, черга мінімальна. Система добре справляється.

```
dCreate = 1.0, dProcess = 0.8, maxQ = 10
-------------RESULTS-------------
CREATE quantity = 999
PROCESS1 quantity = 981
mean length of queue = 2.541657210157467
failure probability = 0.017034068136272545
mean load = 0.8038374770717387
PROCESS2 quantity = 963
mean length of queue = 1.8784297384468431
failure probability = 0.011293634496919919
mean load = 0.7931714078520422
PROCESS3 quantity = 955
mean length of queue = 1.6759233026516036
failure probability = 0.004171011470281543
mean load = 0.7312212788843683
DESPOSE quantity = 955
```

Підвищене навантаження (dProcess / dCreate = 0.8). PROCESS1 завантажений на 80%, черга зросла до 2.5, з'явились відмови 1.7%. Навантаження знижується по ланцюгу: хто не потрапив до PROCESS1, далі не йде.

```
dCreate = 0.5, dProcess = 0.8, maxQ = 10
-------------RESULTS-------------
CREATE quantity = 1976
PROCESS1 quantity = 1241
mean length of queue = 8.227631710593752
failure probability = 0.36941056910569103
mean load = 0.9982774706826916
PROCESS2 quantity = 1165
mean length of queue = 4.299376070948177
failure probability = 0.05668016194331984
mean load = 0.9118275799127536
PROCESS3 quantity = 1122
mean length of queue = 3.426428729357169
failure probability = 0.031088082901554404
mean load = 0.868074409037962
DESPOSE quantity = 1122
```

Інтенсивність надходжень вдвічі вища за час обслуговування (dProcess / dCreate = 1.6). PROCESS1 відхилив 37% вимог, черга досягла 8.2. До DESPOSE дійшло лише 1122 з 1976 згенерованих.

```
dCreate = 1.0, dProcess = 0.8, maxQ = 1
-------------RESULTS-------------
CREATE quantity = 1004
PROCESS1 quantity = 724
mean length of queue = 0.26149874596523126
failure probability = 0.2774451097804391
mean load = 0.5807543667542051
PROCESS2 quantity = 626
mean length of queue = 0.162960119913883
failure probability = 0.13416320885200553
mean load = 0.4786362484997102
PROCESS3 quantity = 560
mean length of queue = 0.1624627329935389
failure probability = 0.10543130990415335
mean load = 0.4740571813628531
DESPOSE quantity = 560
```

Те саме навантаження, що в другому запуску, але черга обмежена до 1 вимоги. PROCESS1 відхилив 27% проти 1.7% при maxQ = 10, при цьому навантаження впало до 0.58: пристрій простоює, бо вимоги відкидаються ще до обслуговування. Обмеження черги не знижує навантаження, а лише збільшує втрати.

## Багатоканальний пристрій

Масив `deviceTnext[i]` зберігає час завершення обслуговування в каналі `i`. `inAct()` шукає перший вільний канал (`deviceTnext[i] == MAX_VALUE`) і записує час завершення. Метод `updateTnext()` синхронізує `Element.tnext` з мінімумом по масиву та встановлює `state` рівним кількості зайнятих каналів — так `Model.simulate()` коректно планує події без змін ззовні. PROCESS1 у ланцюзі налаштовано на 2 канали: `((Process) list.get(1)).setNumDevices(2)`.

```
-------------RESULTS-------------
CREATE quantity = 1059
PROCESS1 quantity = 1059
mean length of queue = 0.04167366591041258
failure probability = 0.0
mean load = 0.26444483148005493
PROCESS2 quantity = 1056
mean length of queue = 0.49035910758537915
failure probability = 0.0028328611898017
mean load = 0.5492249507784379
PROCESS3 quantity = 1053
mean length of queue = 0.4880644300701607
failure probability = 0.002840909090909091
mean load = 0.5392738237761187
DESPOSE quantity = 1053
```

PROCESS1 з двома каналами: жодної відмови, середня черга 0.04 проти 0.34 при одному каналі. Кожен канал завантажений на 26%, сумарна потужність задіяна на 53%.

## Імовірнісна маршрутизація

Метод `selectNext()` генерує `Math.random()` і обирає наступний елемент при першому перевищенні кумулятивної суми ймовірностей. Модель: `CREATE -> PROCESS1 -> PROCESS2 (60%) або PROCESS3 (40%) -> DESPOSE`.

```java
p1.setNextElements(new Element[]{p2, p3}, new double[]{0.6, 0.4});
```

```
-------------RESULTS-------------
CREATE quantity = 1026
PROCESS1 quantity = 1020
mean length of queue = 0.42554051465124904
failure probability = 0.005847953216374269
mean load = 0.49575552937911943
PROCESS2 quantity = 624
mean length of queue = 0.10200974285439929
failure probability = 0.0016
mean load = 0.3118983352876999
PROCESS3 quantity = 395
mean length of queue = 0.05930626264172922
failure probability = 0.0
mean load = 0.19672671031254613
DESPOSE quantity = 1019
```

PROCESS2 отримав 624 вимоги, PROCESS3 отримав 395, що відповідає заданим ймовірностям 60/40.

## Висновок

Реалізовано імітаційну модель мережі масового обслуговування з об'єктно-орієнтованим підходом. Верифікація підтвердила залежність показників від параметрів: зростання навантаження збільшує чергу та ймовірність відмови, обмеження черги збільшує відмови при помірному навантаженні. Два канали усунули відмови і скоротили чергу вчетверо. Імовірнісна маршрутизація розподілила вимоги між приладами відповідно до заданих ймовірностей.
