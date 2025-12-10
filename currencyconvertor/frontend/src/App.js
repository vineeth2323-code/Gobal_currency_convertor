import React, { useState, useEffect, useRef, useCallback, useMemo } from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';
import 'bootstrap/dist/css/bootstrap.min.css';
import './App.css';
import GrowthAnalysis from './components/GrowthAnalysis';
import AlertManager from './components/AlertManager';
import MobileConverter from './components/MobileConverter';
import UserRegistration from './components/UserRegistration';
function App() {
  const { t, i18n } = useTranslation();
  
  // Dynamic API URL for mobile/desktop
  const getApiBaseUrl = useCallback(() => {
    const isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent);
    
    if (isMobile && process.env.REACT_APP_NGROK_URL) {
      return `${process.env.REACT_APP_NGROK_URL}/api/currency`;
    }
    
    return process.env.REACT_APP_API_URL || 'http://localhost:8080/api/currency';
  }, []);

  const [API_BASE_URL, setAPI_BASE_URL] = useState(getApiBaseUrl());
  const [isMobile, setIsMobile] = useState(false);
  
  // State management
  const [currencies, setCurrencies] = useState([]);
  const [fromCurrency, setFromCurrency] = useState('USD');
  const [toCurrency, setToCurrency] = useState('EUR');
  const [amount, setAmount] = useState(1);
  const [convertedAmount, setConvertedAmount] = useState(0);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [apiStatus, setApiStatus] = useState('checking');
  const [activeTab, setActiveTab] = useState('converter');
  const [showFromDropdown, setShowFromDropdown] = useState(false);
  const [showToDropdown, setShowToDropdown] = useState(false);
  const [searchFrom, setSearchFrom] = useState('');
  const [searchTo, setSearchTo] = useState('');
 const [userProfile, setUserProfile] = useState(null);
  const fromDropdownRef = useRef(null);
  const toDropdownRef = useRef(null);

  // Currency details with flags and names
  const currencyDetails = useMemo(() => ({
    USD: { name: 'US Dollar', flag: '🇺🇸' },
    EUR: { name: 'Euro', flag: '🇪🇺' },
    GBP: { name: 'British Pound', flag: '🇬🇧' },
    JPY: { name: 'Japanese Yen', flag: '🇯🇵' },
    INR: { name: 'Indian Rupee', flag: '🇮🇳' },
    CAD: { name: 'Canadian Dollar', flag: '🇨🇦' },
    AUD: { name: 'Australian Dollar', flag: '🇦🇺' },
    CHF: { name: 'Swiss Franc', flag: '🇨🇭' },
    CNY: { name: 'Chinese Yuan', flag: '🇨🇳' },
    SGD: { name: 'Singapore Dollar', flag: '🇸🇬' },
    HKD: { name: 'Hong Kong Dollar', flag: '🇭🇰' },
    KRW: { name: 'South Korean Won', flag: '🇰🇷' },
    BRL: { name: 'Brazilian Real', flag: '🇧🇷' },
    MXN: { name: 'Mexican Peso', flag: '🇲🇽' },
    RUB: { name: 'Russian Ruble', flag: '🇷🇺' },
    ZAR: { name: 'South African Rand', flag: '🇿🇦' },
    AED: { name: 'UAE Dirham', flag: '🇦🇪' },
    TRY: { name: 'Turkish Lira', flag: '🇹🇷' },
    SEK: { name: 'Swedish Krona', flag: '🇸🇪' },
    NZD: { name: 'New Zealand Dollar', flag: '🇳🇿' },
    NOK: { name: 'Norwegian Krone', flag: '🇳🇴' },
    DKK: { name: 'Danish Krone', flag: '🇩🇰' },
    PLN: { name: 'Polish Złoty', flag: '🇵🇱' },
    THB: { name: 'Thai Baht', flag: '🇹🇭' },
    MYR: { name: 'Malaysian Ringgit', flag: '🇲🇾' },
    IDR: { name: 'Indonesian Rupiah', flag: '🇮🇩' },
    PHP: { name: 'Philippine Peso', flag: '🇵🇭' },
    VND: { name: 'Vietnamese Dong', flag: '🇻🇳' },
    SAR: { name: 'Saudi Riyal', flag: '🇸🇦' },
    QAR: { name: 'Qatari Riyal', flag: '🇶🇦' }
  }), []);

  // Close dropdown when clicking outside
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (fromDropdownRef.current && !fromDropdownRef.current.contains(event.target)) {
        setShowFromDropdown(false);
      }
      if (toDropdownRef.current && !toDropdownRef.current.contains(event.target)) {
        setShowToDropdown(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, []);

  // Detect mobile device and update API URL
  useEffect(() => {
    const checkMobile = () => {
      const mobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent);
      setIsMobile(mobile);
      
      // Update API URL based on device
      if (mobile && process.env.REACT_APP_NGROK_URL) {
        setAPI_BASE_URL(`${process.env.REACT_APP_NGROK_URL}/api/currency`);
      } else {
        setAPI_BASE_URL(process.env.REACT_APP_API_URL || 'http://localhost:8080/api/currency');
      }
    };
    
    checkMobile();
    
    // Listen for resize to handle tablet/phone rotation
    window.addEventListener('resize', checkMobile);
    return () => window.removeEventListener('resize', checkMobile);
  }, []);

  useEffect(() => {
    checkApiHealth();
    fetchCurrencies();
    fetchHistory();
  }, [API_BASE_URL]);

  const checkApiHealth = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/health`);
      setApiStatus('connected');
    } catch (err) {
      setApiStatus('disconnected');
      setError(t('error.connection'));
    }
  };

  const fetchCurrencies = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/currencies`);
      if (response.data.success) {
        setCurrencies(response.data.currencies);
      } else {
        throw new Error(response.data.error || t('error.currenciesFailed'));
      }
    } catch (err) {
      console.error('Error fetching currencies:', err);
      setError(t('error.currenciesFailed'));
      setCurrencies(Object.keys(currencyDetails));
    }
  };

  const fetchHistory = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/history`);
      if (response.data.success) {
        setHistory(response.data.history);
      } else {
        throw new Error(response.data.error || t('error.historyFailed'));
      }
    } catch (err) {
      console.error('Error fetching history:', err);
      setError(t('error.historyFailed'));
    }
  };

  const handleConvert = async (e) => {
    if (e) e.preventDefault();
    if (!amount || amount <= 0) {
      setError(t('error.invalidAmount'));
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');

    try {
      const response = await axios.post(`${API_BASE_URL}/convert`, {
        fromCurrency,
        toCurrency,
        amount: parseFloat(amount)
      });

      if (response.data.success) {
        setConvertedAmount(response.data.convertedAmount);
        setSuccess(t('result.success', { from: fromCurrency, to: toCurrency }));
        fetchHistory();
        setTimeout(() => setSuccess(''), 3000);
      } else {
        setError(response.data.error || t('error.conversionFailed'));
      }
    } catch (err) {
      const errorMessage = err.response?.data?.error || 
                          err.response?.data?.message || 
                          t('error.connection');
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const swapCurrencies = () => {
    setFromCurrency(toCurrency);
    setToCurrency(fromCurrency);
    setConvertedAmount(0);
    setError('');
    setSuccess('');
  };

  const handleFromCurrencySelect = (currency) => {
    setFromCurrency(currency);
    setShowFromDropdown(false);
    setSearchFrom('');
  };

  const handleToCurrencySelect = (currency) => {
    setToCurrency(currency);
    setShowToDropdown(false);
    setSearchTo('');
  };

  const changeLanguage = (lng) => {
    i18n.changeLanguage(lng);
  };

  // Filter currencies based on search
  const filteredFromCurrencies = useMemo(() => 
    currencies.filter(currency => 
      currency.toLowerCase().includes(searchFrom.toLowerCase()) ||
      currencyDetails[currency]?.name.toLowerCase().includes(searchFrom.toLowerCase())
    ), [currencies, searchFrom, currencyDetails]
  );

  const filteredToCurrencies = useMemo(() => 
    currencies.filter(currency => 
      currency.toLowerCase().includes(searchTo.toLowerCase()) ||
      currencyDetails[currency]?.name.toLowerCase().includes(searchTo.toLowerCase())
    ), [currencies, searchTo, currencyDetails]
  );

  const formatCurrency = (value, currency) => {
    try {
      return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: currency,
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      }).format(value);
    } catch (error) {
      return `${value} ${currency}`; // Fallback
    }
  };

  const formatDate = (timestamp) => {
    const date = new Date(timestamp);
    return date.toLocaleString(i18n.language, {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getCurrencyDisplay = (currency) => {
    const details = currencyDetails[currency];
    return details ? `${details.flag} ${currency} - ${details.name}` : currency;
  };

  const getSelectedCurrencyDisplay = (currency) => {
    const details = currencyDetails[currency];
    return details ? `${details.flag} ${currency}` : currency;
  };

  // Mobile App Component
  const MobileApp = () => (
    <div className="App mobile-app">
      <div className="container-fluid px-3">
        {/* Mobile Header */}
        <div className="row py-2 bg-primary text-white sticky-top">
          <div className="col-8">
            <h5 className="mb-0">💰 {t('converter.title')}</h5>
            <small>
              {apiStatus === 'connected' ? '✅ Online' : '❌ Offline'}
              {process.env.REACT_APP_NGROK_URL && ' • 🌐 Mobile'}
            </small>
          </div>
          <div className="col-4 text-end">
            <select 
              className="form-select form-select-sm" 
              value={i18n.language}
              onChange={(e) => changeLanguage(e.target.value)}
            >
              <option value="en">EN</option>
              <option value="hi">HI</option>
              <option value="te">TE</option>
            </select>
          </div>
        </div>

        {/* Mobile Tabs */}
        <div className="row my-2">
          <div className="col-12">
            <div className="btn-group w-100" role="group">
              <button 
                className={`btn ${activeTab === 'converter' ? 'btn-primary' : 'btn-outline-primary'} mobile-tab-btn`}
                onClick={() => setActiveTab('converter')}
              >
                💰 {t('nav.converter')}
              </button>
              <button 
                className={`btn ${activeTab === 'alerts' ? 'btn-primary' : 'btn-outline-primary'} mobile-tab-btn`}
                onClick={() => setActiveTab('alerts')}
              >
                ⏰ {t('nav.alerts')}
              </button>
              <button 
                className={`btn ${activeTab === 'analysis' ? 'btn-primary' : 'btn-outline-primary'} mobile-tab-btn`}
                onClick={() => setActiveTab('analysis')}
              >
                📊 {t('nav.analysis')}
              </button>
              <button 
  className={`btn ${activeTab === 'profile' ? 'btn-primary' : 'btn-outline-primary'} mobile-tab-btn`}
  onClick={() => setActiveTab('profile')}
>
  👤 Profile
</button>
            </div>
          </div>
        </div>

        {/* Tab Content */}
        <div className="row">
          <div className="col-12">
            {activeTab === 'converter' && (
              <MobileConverter
                fromCurrency={fromCurrency}
                toCurrency={toCurrency}
                amount={amount}
                convertedAmount={convertedAmount}
                loading={loading}
                error={error}
                success={success}
                currencies={currencies}
                currencyDetails={currencyDetails}
                onFromCurrencyChange={handleFromCurrencySelect}
                onToCurrencyChange={handleToCurrencySelect}
                onAmountChange={setAmount}
                onConvert={handleConvert}
                onSwap={swapCurrencies}
                getSelectedCurrencyDisplay={getSelectedCurrencyDisplay}
                searchFrom={searchFrom}
                setSearchFrom={setSearchFrom}
                searchTo={searchTo}
                setSearchTo={setSearchTo}
                showFromDropdown={showFromDropdown}
                setShowFromDropdown={setShowFromDropdown}
                showToDropdown={showToDropdown}
                setShowToDropdown={setShowToDropdown}
                filteredFromCurrencies={filteredFromCurrencies}
                filteredToCurrencies={filteredToCurrencies}
                fromDropdownRef={fromDropdownRef}
                toDropdownRef={toDropdownRef}
              />
            )}
            
            {activeTab === 'alerts' && (
              <div className="mobile-section">
                <AlertManager 
                  currencyDetails={currencyDetails}
                  userId="user123"
                  isMobile={true}
                  API_BASE_URL={API_BASE_URL}
                />
              </div>
            )}
            
            {activeTab === 'analysis' && (
              <div className="mobile-section">
                <GrowthAnalysis 
                  fromCurrency={fromCurrency}
                  toCurrency={toCurrency}
                  currencyDetails={currencyDetails}
                  isMobile={true}
                  API_BASE_URL={API_BASE_URL}
                />
              </div>
            )}
            {activeTab === 'profile' && (
  <UserRegistration 
    userId="user123"
    isMobile={isMobile}
    API_BASE_URL={API_BASE_URL}
    onRegistrationComplete={setUserProfile}
  />
)}
          </div>
        </div>
      </div>
    </div>
  );

  // Desktop App Component
  const DesktopApp = () => (
    <div className="App desktop-app">
      <div className="container mt-4">
        {/* Language Selector */}
        <div className="row justify-content-center mb-3">
          <div className="col-md-10">
            <div className="d-flex justify-content-between align-items-center">
              <div className={`alert ${apiStatus === 'connected' ? 'alert-success' : 'alert-danger'} mb-0 text-center flex-grow-1 me-3`}>
                <small>
                  {apiStatus === 'connected' ? '✅' : '❌'} 
                  {apiStatus === 'connected' 
                    ? t('api.connected', { count: currencies.length })
                    : t('api.disconnected')
                  }
                  {process.env.REACT_APP_NGROK_URL && ' • 🌐 Mobile Access Enabled'}
                </small>
              </div>
              <div className="language-selector">
                <select 
                  className="form-select form-select-sm" 
                  value={i18n.language}
                  onChange={(e) => changeLanguage(e.target.value)}
                  style={{maxWidth: '150px'}}
                >
                  <option value="en">🇺🇸 English</option>
                  <option value="hi">🇮🇳 Hindi</option>
                  <option value="te">🇮🇳 Telugu</option>
                </select>
              </div>
            </div>
          </div>
        </div>

        <div className="row justify-content-center">
          <div className="col-md-10">
            {/* Navigation Tabs */}
            <ul className="nav nav-pills mb-4 justify-content-center">
              <li className="nav-item">
                <button 
                  className={`nav-link ${activeTab === 'converter' ? 'active' : ''}`}
                  onClick={() => setActiveTab('converter')}
                >
                  {t('nav.converter')}
                </button>
              </li>
              <li className="nav-item">
                <button 
                  className={`nav-link ${activeTab === 'alerts' ? 'active' : ''}`}
                  onClick={() => setActiveTab('alerts')}
                >
                  {t('nav.alerts')}
                </button>
              </li>
              <li className="nav-item">
                <button 
                  className={`nav-link ${activeTab === 'analysis' ? 'active' : ''}`}
                  onClick={() => setActiveTab('analysis')}
                >
                  {t('nav.analysis')}
                </button>
                
              </li>
            </ul>

            {/* Alerts Tab */}
            {activeTab === 'alerts' && (
              <AlertManager 
                currencyDetails={currencyDetails}
                userId="user123"
                isMobile={false}
                API_BASE_URL={API_BASE_URL}
              />
            )}

            {/* Converter Tab */}
            {activeTab === 'converter' && (
              <>
                {/* Main Converter Card */}
                <div className="card shadow-lg border-0">
                  <div className="card-header bg-primary text-white py-3">
                    <h2 className="text-center mb-0">
                      {t('converter.title')}
                    </h2>
                  </div>
                  
                  <div className="card-body p-4">
                    {error && (
                      <div className="alert alert-danger alert-dismissible fade show" role="alert">
                        <strong>{i18n.language === 'en' ? 'Error:' : i18n.language === 'hi' ? 'त्रुटि:' : 'లోపం:'}</strong> {error}
                        <button type="button" className="btn-close" onClick={() => setError('')}></button>
                      </div>
                    )}

                    {success && (
                      <div className="alert alert-success alert-dismissible fade show" role="alert">
                        <strong>{i18n.language === 'en' ? 'Success!' : i18n.language === 'hi' ? 'सफलता!' : 'విజయం!'}</strong> {success}
                        <button type="button" className="btn-close" onClick={() => setSuccess('')}></button>
                      </div>
                    )}

                    <form onSubmit={handleConvert}>
                      <div className="row mb-4">
                        {/* From Currency */}
                        <div className="col-md-5">
                          <label htmlFor="fromCurrency" className="form-label fw-semibold">
                            {t('converter.from')}
                          </label>
                          <div className="custom-dropdown" ref={fromDropdownRef}>
                            <button
                              type="button"
                              className="form-select form-select-lg dropdown-toggle"
                              onClick={() => setShowFromDropdown(!showFromDropdown)}
                            >
                              {getSelectedCurrencyDisplay(fromCurrency)}
                            </button>
                            
                            {showFromDropdown && (
                              <div className="dropdown-menu show custom-dropdown-menu">
                                <div className="dropdown-search p-2 border-bottom">
                                  <input
                                    type="text"
                                    className="form-control"
                                    placeholder={t('common.search')}
                                    value={searchFrom}
                                    onChange={(e) => setSearchFrom(e.target.value)}
                                    onClick={(e) => e.stopPropagation()}
                                  />
                                </div>
                                <div className="dropdown-options">
                                  {filteredFromCurrencies.map(currency => (
                                    <button
                                      key={`from-${currency}`}
                                      type="button"
                                      className={`dropdown-item ${fromCurrency === currency ? 'active' : ''}`}
                                      onClick={() => handleFromCurrencySelect(currency)}
                                    >
                                      <span className="currency-flag">{currencyDetails[currency]?.flag}</span>
                                      <span className="currency-code">{currency}</span>
                                      <span className="currency-name">{currencyDetails[currency]?.name}</span>
                                    </button>
                                  ))}
                                  {filteredFromCurrencies.length === 0 && (
                                    <div className="dropdown-item text-muted">
                                      {t('common.noResults')}
                                    </div>
                                  )}
                                </div>
                              </div>
                            )}
                          </div>
                        </div>

                        {/* Swap Button */}
                        <div className="col-md-2 d-flex align-items-center justify-content-center">
                          <button
                            type="button"
                            className="btn btn-outline-primary btn-lg rounded-circle swap-button"
                            onClick={swapCurrencies}
                            title={t('converter.swap')}
                          >
                            ⇄
                          </button>
                        </div>

                        {/* To Currency */}
                        <div className="col-md-5">
                          <label htmlFor="toCurrency" className="form-label fw-semibold">
                            {t('converter.to')}
                          </label>
                          <div className="custom-dropdown" ref={toDropdownRef}>
                            <button
                              type="button"
                              className="form-select form-select-lg dropdown-toggle"
                              onClick={() => setShowToDropdown(!showToDropdown)}
                            >
                              {getSelectedCurrencyDisplay(toCurrency)}
                            </button>
                            
                            {showToDropdown && (
                              <div className="dropdown-menu show custom-dropdown-menu">
                                <div className="dropdown-search p-2 border-bottom">
                                  <input
                                    type="text"
                                    className="form-control"
                                    placeholder={t('common.search')}
                                    value={searchTo}
                                    onChange={(e) => setSearchTo(e.target.value)}
                                    onClick={(e) => e.stopPropagation()}
                                  />
                                </div>
                                <div className="dropdown-options">
                                  {filteredToCurrencies.map(currency => (
                                    <button
                                      key={`to-${currency}`}
                                      type="button"
                                      className={`dropdown-item ${toCurrency === currency ? 'active' : ''}`}
                                      onClick={() => handleToCurrencySelect(currency)}
                                    >
                                      <span className="currency-flag">{currencyDetails[currency]?.flag}</span>
                                      <span className="currency-code">{currency}</span>
                                      <span className="currency-name">{currencyDetails[currency]?.name}</span>
                                    </button>
                                  ))}
                                  {filteredToCurrencies.length === 0 && (
                                    <div className="dropdown-item text-muted">
                                      {t('common.noResults')}
                                    </div>
                                  )}
                                </div>
                              </div>
                            )}
                          </div>
                        </div>
                      </div>

                      {/* Amount Input */}
                      <div className="mb-4">
                        <label htmlFor="amount" className="form-label fw-semibold">
                          {t('converter.amount')}
                        </label>
                        <input
                          type="number"
                          className="form-control form-control-lg"
                          id="amount"
                          value={amount}
                          onChange={(e) => setAmount(e.target.value)}
                          min="0.01"
                          step="0.01"
                          placeholder={t('converter.amount')}
                          required
                        />
                        <div className="form-text">
                          {t('converter.amountHelp', { currency: fromCurrency })}
                        </div>
                      </div>

                      {/* Convert Button */}
                      <button
                        type="submit"
                        className="btn btn-primary btn-lg w-100 py-3 fw-bold convert-button"
                        disabled={loading}
                      >
                        {loading ? (
                          <>
                            <span className="spinner-border spinner-border-sm me-2" role="status"></span>
                            {t('converter.converting')}
                          </>
                        ) : (
                          <>
                            💰 {t('converter.convertButton', { from: fromCurrency, to: toCurrency })}
                          </>
                        )}
                      </button>
                    </form>

                    {/* Conversion Result */}
                    {convertedAmount > 0 && (
                      <div className="mt-4 p-4 bg-success text-white rounded text-center shadow result-card">
                        <h3 className="mb-2">
                          {formatCurrency(parseFloat(amount), fromCurrency)} = 
                          <br />
                          <strong>{formatCurrency(convertedAmount, toCurrency)}</strong>
                        </h3>
                        <p className="mb-0 opacity-75">
                          {t('result.rate')}: 1 {fromCurrency} = {(convertedAmount / amount).toFixed(6)} {toCurrency}
                        </p>
                        <small className="opacity-75">{t('result.saved')}</small>
                      </div>
                    )}
                  </div>
                </div>

                {/* Conversion History */}
                <div className="card mt-4 shadow-lg border-0">
                  <div className="card-header bg-secondary text-white py-3">
                    <div className="d-flex justify-content-between align-items-center">
                      <h5 className="mb-0">{t('history.title')}</h5>
                      <button 
                        className="btn btn-sm btn-light"
                        onClick={fetchHistory}
                        title={t('history.refresh')}
                      >
                        🔄 {t('history.refresh')}
                      </button>
                    </div>
                  </div>
                  
                  <div className="card-body">
                    {history.length === 0 ? (
                      <div className="text-center py-4">
                        <p className="text-muted mb-2">{t('history.empty')}</p>
                        <p className="text-muted small">
                          {t('history.emptyHelp')}
                        </p>
                      </div>
                    ) : (
                      <div className="table-responsive">
                        <table className="table table-striped table-hover">
                          <thead className="table-dark">
                            <tr>
                              <th>{t('history.fromTo')}</th>
                              <th>{t('history.amount')}</th>
                              <th>{t('history.converted')}</th>
                              <th>{t('history.rate')}</th>
                              <th>{t('history.date')}</th>
                            </tr>
                          </thead>
                          <tbody>
                            {history.map((record) => (
                              <tr key={record.id}>
                                <td>
                                  <strong>
                                    {currencyDetails[record.fromCurrency]?.flag} {record.fromCurrency} → 
                                    {currencyDetails[record.toCurrency]?.flag} {record.toCurrency}
                                  </strong>
                                </td>
                                <td>{record.amount.toFixed(2)}</td>
                                <td className="text-success fw-bold">
                                  {record.convertedAmount.toFixed(2)}
                                </td>
                                <td>
                                  <small className="text-muted">
                                    {record.exchangeRate.toFixed(6)}
                                  </small>
                                </td>
                                <td>
                                  <small className="text-muted">
                                    {formatDate(record.timestamp)}
                                  </small>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                        <div className="text-muted small text-center mt-2">
                          {t('history.showing', { 
                            count: history.length,
                            s: history.length !== 1 ? 's' : ''
                          })}
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              </>
            )}

            {/* Growth Analysis Tab */}
            {activeTab === 'analysis' && (
              <GrowthAnalysis 
                fromCurrency={fromCurrency}
                toCurrency={toCurrency}
                currencyDetails={currencyDetails}
                isMobile={false}
                API_BASE_URL={API_BASE_URL}
              />
            )}
          </div>
        </div>
      </div>
    </div>
  );

  // Render mobile or desktop based on detection
  return isMobile ? <MobileApp /> : <DesktopApp />;
}

export default App;