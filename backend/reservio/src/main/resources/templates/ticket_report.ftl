<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8" />
    <title>Билет №${ticket.number()}</title>
    <style>
        @font-face {
            font-family: 'TimesNewRoman';
            src: url('fonts/times.ttf') format('truetype');
        }
        body {
            font-family: 'TimesNewRoman', sans-serif;
            font-size: 12px;
            padding: 0;
            margin: 0;
            width: 100%;
        }
        .ticket-table {
            width: 100%;
            border-collapse: collapse;
        }
        .main-ticket {
            width: calc(100% - 120px);
            border: 2px solid #000;
            padding: 10px;
            position: relative;
            background: #fff;
        }
        .stub {
            text-align: center;
            transform: rotate(90deg);
            font-weight: bold;
            font-size: 9px;
            background: #fff;
        }
        .header {
            text-align: center;
            margin-bottom: 10px;
        }
        .header h1 {
            font-size: 24px;
            margin: 0;
            font-weight: bold;
        }
        .header h2 {
            font-size: 18px;
            margin: 5px 0 10px 0;
            font-weight: bold;
        }
        .event-title {
            font-size: 16px;
            font-weight: bold;
            margin: 10px 0;
            text-align: center;
        }
        .field {
            margin: 8px 0;
            display: flex;
            align-items: center;
        }
        .label {
            font-weight: bold;
            width: 80px;
            white-space: nowrap;
            font-weight: bold;
        }
        .value {
            flex: 1;
            border-bottom: 1px solid #000;
            padding: 2px 4px;
            min-width: 60px;
            font-weight: bold;
        }
        .control {
            position: absolute;
            top: 10px;
            right: 10px;
            font-size: 16px;
            font-weight: bold;
        }
        .footer {
            weight: 200 px;
            text-align: center;
            font-size: 12px;
            font-weight: bold;
            color: #595959;
        }
    </style>
</head>
<body>
    <table class="ticket-table">
        <tr>
            <!-- Основной билет -->
            <td>
                <div class="main-ticket">
                    <div class="header">
                        <h1>Событие ${ticket.eventName()}</h1>
                        <h2 class="header">Билет</h2>
                    </div>

                    <div class="field">
                        <span class="label">Серия</span>
                        <span class="value">${ticket.series()}</span>
                        <span class="label">ИК</span>
                        <span class="value">${ticket.ik()}</span>
                        <span class="label">№</span>
                        <span class="value">${ticket.number()}</span>
                    </div>

                    <div class="field">
                        <span class="label">Ряд</span>
                        <span class="value">${ticket.row()}</span>
                        <span class="label">Место</span>
                        <span class="value">${ticket.seat()}</span>
                    </div>

                    <div class="field">
                        <span class="label">Цена</span>
                        <span class="value">${ticket.price()} ₽</span>
                    </div>

                    <div class="event-title">
                        Дата и место проведения: ${eventDate} г. ${ticket.eventLocation()}
                    </div>

                    <div class="footer">
                        <p>Утвержден приказом Министерства Культуры РФ 25 февраля 2000 г. № 20Н</p>
                    </div>
                </div>
            </td>

            <!-- Корешок (СТРОГО СПРАВА) -->
            <td class="main-ticket">
                <div class="stub">КОНТРОЛЬ<br/>
                КОРЕШОК БИЛЕТА<br/>
                Ряд ${ticket.row()}<br/>
                Серия ${ticket.series()}<br/>
                ИК ${ticket.ik()}<br/>
                № ${ticket.number()}</div>
            </td>
        </tr>
    </table>
</body>
</html>