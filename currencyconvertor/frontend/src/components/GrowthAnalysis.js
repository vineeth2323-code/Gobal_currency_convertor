import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js';
import { Line, Bar } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

const GrowthAnalysis = ({ fromCurrency, toCurrency, currencyDetails }) => {
  const { t, i18n } = useTranslation();
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [timeRange, setTimeRange] = useState('5y'); // 6m, 1y, 2y, 5y
  const [chartType, setChartType] = useState('line'); // line, bar

  const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api/currency';

  useEffect(() => {
    if (fromCurrency && toCurrency && fromCurrency !== toCurrency) {
      fetchGrowthAnalysis();
    }
  }, [fromCurrency, toCurrency, timeRange]);

  const fetchGrowthAnalysis = async () => {
    setLoading(true);
    setError('');
    
    try {
      const response = await axios.get(
        `${API_BASE_URL}/growth/${fromCurrency}/${toCurrency}`,
        {
          params: { range: timeRange },
          timeout: 10000
        }
      );
      
      if (response.data.success) {
        setAnalysis(response.data);
      } else {
        setError(response.data.error || t('analysis.failed'));
      }
    } catch (err) {
      console.error('Growth analysis error:', err);
      if (err.code === 'ECONNABORTED') {
        setError(t('errors.timeout'));
      } else if (err.response?.status === 404) {
        setError(t('errors.notFound'));
      } else {
        setError(err.response?.data?.error || t('errors.connection'));
      }
    } finally {
      setLoading(false);
    }
  };

  const getTrendIcon = (trend) => {
    switch(trend) {
      case 'BULLISH': return '📈';
      case 'BEARISH': return '📉';
      case 'STABLE': return '➡️';
      default: return '📊';
    }
  };

  const getRiskColor = (riskLevel) => {
    switch(riskLevel) {
      case 'LOW': return 'success';
      case 'MEDIUM': return 'warning';
      case 'HIGH': return 'danger';
      default: return 'secondary';
    }
  };

  const getRecommendationColor = (recommendation) => {
    switch(recommendation) {
      case 'BUY': return 'success';
      case 'SELL': return 'danger';
      case 'HOLD': return 'warning';
      default: return 'secondary';
    }
  };

  // Enhanced chart options
  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    interaction: {
      mode: 'index',
      intersect: false,
    },
    plugins: {
      legend: {
        position: 'top',
        labels: {
          usePointStyle: true,
          padding: 20,
          font: {
            size: 12
          }
        }
      },
      title: {
        display: true,
        text: i18n.language === 'en' 
          ? `${fromCurrency}/${toCurrency} Exchange Rate Trend`
          : i18n.language === 'hi'
          ? `${fromCurrency}/${toCurrency} विनिमय दर प्रवृत्ति`
          : `${fromCurrency}/${toCurrency} ఎక్స్ఛేంజ్ రేట్ ట్రెండ్`,
        font: {
          size: 16,
          weight: 'bold'
        },
        padding: 20
      },
      tooltip: {
        backgroundColor: 'rgba(0, 0, 0, 0.8)',
        titleFont: { size: 14 },
        bodyFont: { size: 13 },
        padding: 12,
        cornerRadius: 8,
        displayColors: true,
        callbacks: {
          label: function(context) {
            return `${context.dataset.label}: ${context.parsed.y.toFixed(4)}`;
          }
        }
      }
    },
    scales: {
      x: {
        grid: {
          color: 'rgba(0, 0, 0, 0.1)',
        },
        ticks: {
          maxRotation: 45,
          minRotation: 45
        }
      },
      y: {
        grid: {
          color: 'rgba(0, 0, 0, 0.1)',
        },
        beginAtZero: false,
        ticks: {
          callback: function(value) {
            return value.toFixed(4);
          }
        }
      }
    },
    elements: {
      line: {
        tension: 0.4
      },
      point: {
        radius: 3,
        hoverRadius: 6,
        hitRadius: 10
      }
    }
  };

  const prepareChartData = () => {
    if (!analysis?.chartData) return null;

    const data = analysis.chartData;
    const labels = data.map(item => {
      const date = new Date(item.date);
      if (timeRange === '6m') {
        return date.toLocaleDateString(i18n.language, { month: 'short', day: 'numeric' });
      } else {
        return date.toLocaleDateString(i18n.language, { month: 'short', year: 'numeric' });
      }
    });

    const rates = data.map(item => item.exchangeRate);

    // Calculate moving average based on time range
    const period = timeRange === '6m' ? 7 : 6; // 7 days for 6m, 6 months for others
    const movingAverage = rates.map((_, index, array) => {
      if (index < period) return null;
      const slice = array.slice(index - period, index + 1);
      return slice.reduce((a, b) => a + b, 0) / slice.length;
    });

    return {
      labels,
      datasets: [
        {
          label: i18n.language === 'en' ? 'Exchange Rate' : i18n.language === 'hi' ? 'विनिमय दर' : 'ఎక్స్ఛేంజ్ రేట్',
          data: rates,
          borderColor: 'rgb(59, 130, 246)',
          backgroundColor: 'rgba(59, 130, 246, 0.1)',
          fill: true,
          borderWidth: 3,
          pointBackgroundColor: 'rgb(59, 130, 246)',
          pointBorderColor: '#fff',
          pointBorderWidth: 2,
          pointHoverBackgroundColor: '#fff',
          pointHoverBorderColor: 'rgb(59, 130, 246)',
          pointHoverBorderWidth: 3
        },
        {
          label: i18n.language === 'en' ? `Moving Average (${timeRange === '6m' ? '7D' : '6M'})` 
                 : i18n.language === 'hi' ? `मूविंग एवरेज (${timeRange === '6m' ? '7D' : '6M'})` 
                 : `మూవింగ్ ఎవరేజ్ (${timeRange === '6m' ? '7D' : '6M'})`,
          data: movingAverage,
          borderColor: 'rgb(239, 68, 68)',
          borderWidth: 2,
          borderDash: [5, 5],
          pointRadius: 0,
          fill: false
        }
      ]
    };
  };

  const preparePredictionChart = () => {
    if (!analysis?.prediction) return null;

    const historicalGrowth = analysis.growthMetrics?.totalGrowth5Y || 0;
    const predictedGrowth = analysis.prediction?.predictedGrowthNextYear || 0;
    
    return {
      labels: [t('analysis.historicalGrowth'), t('analysis.predictedGrowth')],
      datasets: [
        {
          label: t('analysis.growthPercentage'),
          data: [historicalGrowth, predictedGrowth],
          backgroundColor: [
            'rgba(59, 130, 246, 0.8)',
            'rgba(34, 197, 94, 0.8)'
          ],
          borderColor: [
            'rgb(59, 130, 246)',
            'rgb(34, 197, 94)'
          ],
          borderWidth: 2,
          borderRadius: 8,
          borderSkipped: false,
        }
      ]
    };
  };

  const handleTimeRangeChange = (range) => {
    setTimeRange(range);
  };

  if (loading) {
    return (
      <div className="card shadow-lg border-0 growth-card">
        <div className="card-body text-center py-5">
          <div className="spinner-border text-primary mb-3" style={{width: '3rem', height: '3rem'}} role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <h5 className="text-primary">{t('common.loading')}</h5>
          <p className="text-muted">
            {t('analysis.analyzingPatterns')}
          </p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="card shadow-lg border-0 growth-card">
        <div className="card-body text-center py-5">
          <div className="error-icon mb-3" style={{fontSize: '4rem'}}>❌</div>
          <div className="alert alert-danger">
            <strong>{t('common.error')}:</strong> {error}
          </div>
          <button className="btn btn-primary btn-lg mt-3" onClick={fetchGrowthAnalysis}>
            {t('analysis.retryAnalysis')}
          </button>
        </div>
      </div>
    );
  }

  if (!analysis) {
    return (
      <div className="card shadow-lg border-0 growth-card">
        <div className="card-body text-center py-5">
          <div className="analysis-icon mb-3" style={{fontSize: '4rem'}}>📊</div>
          <h5 className="text-muted">
            {t('analysis.title')}
          </h5>
          <p className="text-muted">
            {t('analysis.selectCurrencies')}
          </p>
        </div>
      </div>
    );
  }

  const chartData = prepareChartData();
  const predictionChartData = preparePredictionChart();

  return (
    <div className="growth-analysis-container">
      {/* Header Card */}
      <div className="card shadow-lg border-0 growth-header-card mb-4">
        <div className="card-body">
          <div className="row align-items-center">
            <div className="col-md-6">
              <h2 className="mb-2 gradient-text">
                📈 {t('nav.analysis')}: {fromCurrency} → {toCurrency}
              </h2>
              <p className="text-muted mb-0">
                {currencyDetails[fromCurrency]?.flag} {currencyDetails[fromCurrency]?.name} {t('common.to')}{' '}
                {currencyDetails[toCurrency]?.flag} {currencyDetails[toCurrency]?.name}
              </p>
            </div>
            <div className="col-md-6">
              <div className="d-flex gap-2 flex-wrap justify-content-md-end">
                <div className="btn-group">
                  <button 
                    className={`btn ${chartType === 'line' ? 'btn-primary' : 'btn-outline-primary'}`}
                    onClick={() => setChartType('line')}
                  >
                    📈 {t('analysis.line')}
                  </button>
                  <button 
                    className={`btn ${chartType === 'bar' ? 'btn-primary' : 'btn-outline-primary'}`}
                    onClick={() => setChartType('bar')}
                  >
                    📊 {t('analysis.bar')}
                  </button>
                </div>
                <div className="btn-group">
                  {['6m', '1y', '2y', '5y'].map((range) => (
                    <button
                      key={range}
                      className={`btn ${timeRange === range ? 'btn-info' : 'btn-outline-info'}`}
                      onClick={() => handleTimeRangeChange(range)}
                    >
                      {range.toUpperCase()}
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="row">
        {/* Key Metrics */}
        <div className="col-lg-3 mb-4">
          <div className="card h-100 shadow-sm metric-card">
            <div className="card-body text-center">
              <div className="metric-icon mb-3">💰</div>
              <h4 className="metric-value text-primary">
                {analysis.currentRate?.toFixed(4)}
              </h4>
              <p className="metric-label">
                {t('analysis.currentRate')}
              </p>
            </div>
          </div>

          <div className="card h-100 shadow-sm metric-card mt-3">
            <div className="card-body text-center">
              <div className="metric-icon mb-3">{getTrendIcon(analysis.growthMetrics?.trend)}</div>
              <h4 className={`metric-value text-${analysis.growthMetrics?.trend === 'BULLISH' ? 'success' : analysis.growthMetrics?.trend === 'BEARISH' ? 'danger' : 'secondary'}`}>
                {analysis.growthMetrics?.totalGrowth5Y}%
              </h4>
              <p className="metric-label">
                {t('analysis.fiveYearGrowth')}
              </p>
              <span className={`badge bg-${analysis.growthMetrics?.trend === 'BULLISH' ? 'success' : analysis.growthMetrics?.trend === 'BEARISH' ? 'danger' : 'secondary'}`}>
                {analysis.growthMetrics?.trend}
              </span>
            </div>
          </div>

          <div className="card h-100 shadow-sm metric-card mt-3">
            <div className="card-body text-center">
              <div className="metric-icon mb-3">⚡</div>
              <h4 className={`metric-value text-${getRiskColor(analysis.growthMetrics?.riskLevel)}`}>
                {analysis.growthMetrics?.volatility}%
              </h4>
              <p className="metric-label">
                {t('analysis.volatility')}
              </p>
              <span className={`badge bg-${getRiskColor(analysis.growthMetrics?.riskLevel)}`}>
                {analysis.growthMetrics?.riskLevel} {t('common.risk')}
              </span>
            </div>
          </div>
        </div>

        {/* Main Chart */}
        <div className="col-lg-6 mb-4">
          <div className="card shadow-lg border-0 chart-card">
            <div className="card-body">
              {chartData && (
                <div style={{ height: '400px' }}>
                  {chartType === 'line' ? 
                    <Line data={chartData} options={chartOptions} /> :
                    <Bar data={chartData} options={chartOptions} />
                  }
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Predictions & Insights */}
        <div className="col-lg-3 mb-4">
          {/* Prediction Card */}
          <div className="card h-100 shadow-sm prediction-card">
            <div className="card-header bg-gradient-primary text-white">
              <h6 className="mb-0">
                🔮 {t('analysis.nextYearPrediction')}
              </h6>
            </div>
            <div className="card-body">
              <div className="text-center mb-3">
                <h3 className={`text-${getRecommendationColor(analysis.prediction?.recommendation)}`}>
                  {analysis.prediction?.predictedGrowthNextYear}%
                </h3>
                <p className="text-muted small">
                  {t('analysis.expectedGrowth')}
                </p>
              </div>

              <div className="prediction-details">
                <div className="d-flex justify-content-between align-items-center mb-2">
                  <span className="small">
                    {t('analysis.recommendation')}:
                  </span>
                  <span className={`badge bg-${getRecommendationColor(analysis.prediction?.recommendation)}`}>
                    {analysis.prediction?.recommendation}
                  </span>
                </div>
                
                <div className="d-flex justify-content-between align-items-center mb-2">
                  <span className="small">
                    {t('analysis.confidence')}:
                  </span>
                  <span className={`badge bg-${analysis.prediction?.confidence === 'HIGH' ? 'success' : analysis.prediction?.confidence === 'MEDIUM' ? 'warning' : 'danger'}`}>
                    {analysis.prediction?.confidence}
                  </span>
                </div>

                <div className="mt-3">
                  <small className="text-muted">
                    {t('analysis.keyFactors')}:
                  </small>
                  <ul className="small mt-1 ps-3 mb-0">
                    {analysis.prediction?.keyFactors?.map((factor, index) => (
                      <li key={index}>{factor}</li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
          </div>

          {/* Prediction Chart */}
          {predictionChartData && (
            <div className="card mt-3 shadow-sm">
              <div className="card-body">
                <h6 className="text-center mb-3">
                  {t('analysis.growthComparison')}
                </h6>
                <div style={{ height: '200px' }}>
                  <Bar 
                    data={predictionChartData} 
                    options={{
                      responsive: true,
                      maintainAspectRatio: false,
                      plugins: {
                        legend: {
                          display: false
                        }
                      },
                      scales: {
                        y: {
                          beginAtZero: true
                        }
                      }
                    }} 
                  />
                </div>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Additional Insights */}
      <div className="row mt-4">
        <div className="col-md-6">
          <div className="card shadow-sm h-100">
            <div className="card-header bg-light">
              <h6 className="mb-0">
                📋 {t('analysis.yearlyPerformance')}
              </h6>
            </div>
            <div className="card-body">
              {analysis.yearlyAnalysis && Object.entries(analysis.yearlyAnalysis)
                .sort(([a], [b]) => b.localeCompare(a))
                .map(([year, data]) => (
                <div key={year} className="d-flex justify-content-between align-items-center mb-2 p-2 performance-item">
                  <span className="fw-bold">{year}</span>
                  <span className={`badge bg-${data.trend === 'UP' ? 'success' : data.trend === 'DOWN' ? 'danger' : 'secondary'}`}>
                    {data.growth}%
                  </span>
                  <small className="text-muted">{data.trend}</small>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className="col-md-6">
          <div className="card shadow-sm h-100">
            <div className="card-header bg-light">
              <h6 className="mb-0">
                💡 {t('analysis.marketInsights')}
              </h6>
            </div>
            <div className="card-body">
              <div className="insight-item mb-3">
                <div className="d-flex align-items-start">
                  <span className="me-2">📊</span>
                  <div>
                    <small className="fw-bold d-block">
                      {t('analysis.averageAnnualReturn')}
                    </small>
                    <span className="text-success">{analysis.growthMetrics?.averageAnnualReturn}%</span>
                  </div>
                </div>
              </div>
              
              <div className="insight-item mb-3">
                <div className="d-flex align-items-start">
                  <span className="me-2">🎯</span>
                  <div>
                    <small className="fw-bold d-block">
                      {t('analysis.startRate')}
                    </small>
                    <span className="text-info">{analysis.growthMetrics?.startRate}</span>
                  </div>
                </div>
              </div>

              <div className="insight-item">
                <div className="d-flex align-items-start">
                  <span className="me-2">🔄</span>
                  <div>
                    <small className="fw-bold d-block">
                      {t('analysis.analysisPeriod')}
                    </small>
                    <span className="text-muted">{analysis.analysisPeriod}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Refresh Button */}
      <div className="text-center mt-4">
        <button 
          className="btn btn-primary btn-lg"
          onClick={fetchGrowthAnalysis}
          disabled={loading}
        >
          🔄 {t('analysis.refreshAnalysis')}
        </button>
      </div>
    </div>
  );
};

export default GrowthAnalysis;