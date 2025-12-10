import React from 'react';
import { useTranslation } from 'react-i18next';

const MobileConverter = ({ 
  fromCurrency, 
  toCurrency, 
  amount, 
  convertedAmount,
  loading,
  error,
  success,
  currencies,
  currencyDetails,
  onFromCurrencyChange,
  onToCurrencyChange,
  onAmountChange,
  onConvert,
  onSwap,
  getSelectedCurrencyDisplay,
  searchFrom,
  setSearchFrom,
  searchTo,
  setSearchTo,
  showFromDropdown,
  setShowFromDropdown,
  showToDropdown,
  setShowToDropdown,
  filteredFromCurrencies,
  filteredToCurrencies,
  fromDropdownRef,
  toDropdownRef
}) => {
  const { t } = useTranslation();

  return (
    <div className="mobile-converter">
      <div className="card shadow-sm border-0">
        <div className="card-body">
          {/* Currency Selection Row */}
          <div className="row g-2 mb-3">
            <div className="col-5">
              <label className="form-label small fw-bold text-white">{t('converter.from')}</label>
              <div className="dropdown" ref={fromDropdownRef}>
                <button
                  className="btn btn-light w-100 text-start dropdown-toggle d-flex align-items-center justify-content-between"
                  type="button"
                  onClick={() => setShowFromDropdown(!showFromDropdown)}
                >
                  <span>{getSelectedCurrencyDisplay(fromCurrency)}</span>
                </button>
                {showFromDropdown && (
                  <div className="dropdown-menu show w-100" style={{maxHeight: '200px', overflowY: 'auto'}}>
                    <div className="p-2 border-bottom">
                      <input
                        type="text"
                        className="form-control form-control-sm"
                        placeholder={t('common.search')}
                        value={searchFrom}
                        onChange={(e) => setSearchFrom(e.target.value)}
                        onClick={(e) => e.stopPropagation()}
                      />
                    </div>
                    {filteredFromCurrencies.map(currency => (
                      <button
                        key={currency}
                        className="dropdown-item d-flex align-items-center"
                        onClick={() => {
                          onFromCurrencyChange(currency);
                          setShowFromDropdown(false);
                          setSearchFrom('');
                        }}
                      >
                        <span className="currency-flag me-2">{currencyDetails[currency]?.flag}</span>
                        <span className="currency-code fw-bold me-2">{currency}</span>
                        <small className="currency-name text-muted">{currencyDetails[currency]?.name}</small>
                      </button>
                    ))}
                    {filteredFromCurrencies.length === 0 && (
                      <div className="dropdown-item text-muted text-center">
                        {t('common.noResults')}
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
            
            <div className="col-2 d-flex align-items-end justify-content-center">
              <button
                type="button"
                className="btn btn-primary rounded-circle d-flex align-items-center justify-content-center"
                onClick={onSwap}
                style={{width: '40px', height: '40px', marginBottom: '8px'}}
              >
                ⇄
              </button>
            </div>
            
            <div className="col-5">
              <label className="form-label small fw-bold text-white">{t('converter.to')}</label>
              <div className="dropdown" ref={toDropdownRef}>
                <button
                  className="btn btn-light w-100 text-start dropdown-toggle d-flex align-items-center justify-content-between"
                  type="button"
                  onClick={() => setShowToDropdown(!showToDropdown)}
                >
                  <span>{getSelectedCurrencyDisplay(toCurrency)}</span>
                </button>
                {showToDropdown && (
                  <div className="dropdown-menu show w-100" style={{maxHeight: '200px', overflowY: 'auto'}}>
                    <div className="p-2 border-bottom">
                      <input
                        type="text"
                        className="form-control form-control-sm"
                        placeholder={t('common.search')}
                        value={searchTo}
                        onChange={(e) => setSearchTo(e.target.value)}
                        onClick={(e) => e.stopPropagation()}
                      />
                    </div>
                    {filteredToCurrencies.map(currency => (
                      <button
                        key={currency}
                        className="dropdown-item d-flex align-items-center"
                        onClick={() => {
                          onToCurrencyChange(currency);
                          setShowToDropdown(false);
                          setSearchTo('');
                        }}
                      >
                        <span className="currency-flag me-2">{currencyDetails[currency]?.flag}</span>
                        <span className="currency-code fw-bold me-2">{currency}</span>
                        <small className="currency-name text-muted">{currencyDetails[currency]?.name}</small>
                      </button>
                    ))}
                    {filteredToCurrencies.length === 0 && (
                      <div className="dropdown-item text-muted text-center">
                        {t('common.noResults')}
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          </div>

          {/* Amount Input */}
          <div className="mb-3">
            <label className="form-label small fw-bold text-white">{t('converter.amount')}</label>
            <input
              type="number"
              className="form-control form-control-lg"
              value={amount}
              onChange={(e) => onAmountChange(e.target.value)}
              min="0.01"
              step="0.01"
              placeholder="0.00"
              style={{fontSize: '18px'}}
            />
          </div>

          {/* Convert Button */}
          <button
            className="btn btn-success w-100 mb-3 fw-bold py-3"
            onClick={onConvert}
            disabled={loading}
            style={{fontSize: '18px'}}
          >
            {loading ? (
              <>
                <span className="spinner-border spinner-border-sm me-2"></span>
                {t('converter.converting')}
              </>
            ) : (
              `💰 ${t('converter.convertButton', { from: fromCurrency, to: toCurrency })}`
            )}
          </button>

          {/* Error/Success Messages */}
          {error && (
            <div className="alert alert-danger alert-dismissible fade show mb-3" role="alert">
              <small>{error}</small>
              <button type="button" className="btn-close" onClick={() => {}}></button>
            </div>
          )}

          {success && (
            <div className="alert alert-success alert-dismissible fade show mb-3" role="alert">
              <small>{success}</small>
              <button type="button" className="btn-close" onClick={() => {}}></button>
            </div>
          )}

          {/* Result */}
          {convertedAmount > 0 && (
            <div className="alert alert-success text-center">
              <h5 className="mb-1">
                {amount} {fromCurrency} = {convertedAmount.toFixed(2)} {toCurrency}
              </h5>
              <small className="text-muted">
                1 {fromCurrency} = {(convertedAmount / amount).toFixed(6)} {toCurrency}
              </small>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default MobileConverter;