import React, { useState } from 'react';
import { Button, DatePicker, Card, Row, Col, Statistic, message } from 'antd';
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend } from 'chart.js';
import { Bar } from 'react-chartjs-2';
import type { TicketStatistics } from '../utils/models/statystic';
import { fetchTicketStatistics } from '../api/endpoints/report';

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

const { RangePicker } = DatePicker;

const TicketStatisticsPage: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [stats, setStats] = useState<TicketStatistics | null>(null);
    const [dateRange, setDateRange] = useState<[string, string] | null>(null);

    const handleDateChange = (dates: any, dateStrings: [string, string]) => {
        if (dates && dates.length === 2) {
            setDateRange(dateStrings);
            setStats(null);
        } else {
            setDateRange(null);
            setStats(null);
        }
    };

    const handleFetch = async () => {
        if (!dateRange) {
            message.error('Выберите диапазон дат');
            return;
        }

        setLoading(true);
        try {
            const result = await fetchTicketStatistics(dateRange[0], dateRange[1]);
            setStats(result);
        } catch (err) {
            console.error('Ошибка загрузки статистики:', err);
            message.error('Не удалось загрузить статистику');
        } finally {
            setLoading(false);
        }
    };

    const chartData = stats
        ? {
            labels: ['Подтверждено', 'Забронировано', 'Отменено'],
            datasets: [
                {
                    label: 'Количество билетов',
                    data: [stats.confirmed, stats.booked, stats.cancelled],
                    backgroundColor: ['#52c41a', '#faad14', '#f5222d'],
                },
            ],
        }
        : null;

    const chartOptions = {
        responsive: true,
        plugins: {
            legend: { position: 'top' as const },
            title: { display: true, text: 'Статистика билетов' },
        },
    };

    return (
        <div style={{ padding: '24px' }}>
            <h2>Статистика по билетам</h2>

            <Card style={{ marginBottom: 24 }}>
                <Row gutter={16} align="middle">
                    <Col>
                        <RangePicker
                            format="YYYY-MM-DD"
                            onChange={handleDateChange}
                            allowClear
                        />
                    </Col>
                    <Col>
                        <Button
                            type="primary"
                            onClick={handleFetch}
                            loading={loading}
                            disabled={!dateRange}
                        >
                            Загрузить статистику
                        </Button>
                    </Col>
                </Row>
            </Card>

            {stats && (
                <>
                    <Row gutter={16} style={{ marginBottom: 24 }}>
                        <Col span={6}>
                            <Statistic title="Всего билетов" value={stats.totalTickets} />
                        </Col>
                        <Col span={6}>
                            <Statistic title="Подтверждено" value={stats.confirmed} />
                        </Col>
                        <Col span={6}>
                            <Statistic title="Забронировано" value={stats.booked} />
                        </Col>
                        <Col span={6}>
                            <Statistic
                                title="Сумма"
                                value={stats.totalAmount}
                                prefix="₽"
                                precision={2}
                            />
                        </Col>
                    </Row>

                    {stats && chartData && (
                        <Card>
                            <Bar data={chartData} options={chartOptions} />
                        </Card>
                    )}
                </>
            )}
        </div>
    );
};

export default TicketStatisticsPage;