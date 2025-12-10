import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import LanguageDetector from 'i18next-browser-languagedetector';

// Translation resources
const resources = {
  en: {
    translation: {
      // Navigation
      'nav.converter': '💱 Currency Converter',
      'nav.alerts': '🔔 Rate Alerts',
      'nav.analysis': '📈 Growth Analysis',
      
      // Converter
      'converter.title': '💱 Global Currency Converter',
      'converter.from': 'From Currency',
      'converter.to': 'To Currency',
      'converter.amount': 'Amount to Convert',
      'converter.amountHelp': 'Enter the amount in {{currency}} you want to convert',
      'converter.convertButton': '💰 Convert {{from}} to {{to}}',
      'converter.converting': 'Converting...',
      'converter.swap': 'Swap currencies',
      
      // Results
      'result.success': 'Successfully converted {{from}} to {{to}}',
      'result.rate': 'Exchange Rate',
      'result.saved': '✅ Conversion saved to database',
      
      // History
      'history.title': '📊 Conversion History',
      'history.refresh': 'Refresh',
      'history.empty': 'No conversion history yet.',
      'history.emptyHelp': 'Your conversions will appear here and be stored in the database.',
      'history.showing': 'Showing {{count}} conversion{{s}} from MySQL database',
      'history.fromTo': 'From → To',
      'history.amount': 'Amount',
      'history.converted': 'Converted',
      'history.rate': 'Rate',
      'history.date': 'Date & Time',
      
      // API Status
      'api.connected': '✅ Backend API: Connected to MySQL Database | {{count}} Currencies Available',
      'api.disconnected': '❌ Backend API: Disconnected',
      
      // Errors
      'error.invalidAmount': 'Please enter a valid amount',
      'error.conversionFailed': 'Conversion failed',
      'error.connection': 'An error occurred during conversion. Please check your connection.',
      'error.currenciesFailed': 'Failed to load currencies. Using default currencies.',
      'error.historyFailed': 'Failed to load conversion history.',
      
      // Common
      'common.search': 'Search currency...',
      'common.noResults': 'No currencies found',
      'common.loading': 'Loading...'
    },
    'alerts.createNew': 'Create New Alert',
'alerts.createAlert': 'Create Alert',
'alerts.creating': 'Creating Alert...',
'alerts.condition': 'Condition',
'alerts.targetRate': 'Target Rate',
'alerts.above': 'Above',
'alerts.below': 'Below',
'alerts.equal': 'Equal to',
'alerts.active': 'Active',
'alerts.inactive': 'Inactive',
'alerts.triggered': 'Triggered',
'alerts.currencyPair': 'Currency Pair',
'alerts.status': 'Status',
'alerts.created': 'Created',
'alerts.triggered': 'Triggered',
'alerts.actions': 'Actions',
'alerts.activate': 'Activate',
'alerts.deactivate': 'Deactivate',
'alerts.delete': 'Delete',
'alerts.reset': 'Reset',
'alerts.refresh': 'Refresh Alerts',
'alerts.totalAlerts': 'Total Alerts',
'alerts.activeAlerts': 'Active',
'alerts.triggeredAlerts': 'Triggered',
'alerts.inactiveAlerts': 'Inactive',
'alerts.noAlerts': 'No alerts created yet',
'alerts.noAlertsDesc': 'Create your first rate alert to get notified when exchange rates hit your target',
'alerts.createFirstAlert': 'Create First Alert',
'alerts.autoCheck': 'Alerts are automatically checked every 30 seconds',
'alerts.createSuccess': 'Alert created successfully!',
'alerts.createError': 'Failed to create alert',
'alerts.fetchError': 'Failed to fetch alerts',
'alerts.connectionError': 'Connection error',
'alerts.invalidRate': 'Please enter a valid target rate',
'alerts.activated': 'Alert activated successfully',
'alerts.deactivated': 'Alert deactivated successfully',
'alerts.toggleError': 'Failed to toggle alert',
'alerts.deleteConfirm': 'Are you sure you want to delete this alert?',
'alerts.deleteSuccess': 'Alert deleted successfully',
'alerts.deleteError': 'Failed to delete alert',
'alerts.resetSuccess': 'Alert reset successfully',
'alerts.resetError': 'Failed to reset alert',
'alerts.cancel': 'Cancel',
  },
  hi: {
    translation: {
      // Navigation
      'nav.converter': '💱 मुद्रा परिवर्तक',
      'nav.alerts': '🔔 दर अलर्ट',
      'nav.analysis': '📈 विकास विश्लेषण',
      
      // Converter
      'converter.title': '💱 वैश्विक मुद्रा परिवर्तक',
      'converter.from': 'मूल मुद्रा',
      'converter.to': 'लक्ष्य मुद्रा',
      'converter.amount': 'परिवर्तित करने की राशि',
      'converter.amountHelp': '{{currency}} में राशि दर्ज करें जिसे आप परिवर्तित करना चाहते हैं',
      'converter.convertButton': '💰 {{from}} को {{to}} में बदलें',
      'converter.converting': 'परिवर्तित कर रहे हैं...',
      'converter.swap': 'मुद्राएँ बदलें',
      
      // Results
      'result.success': '{{from}} को {{to}} में सफलतापूर्वक परिवर्तित किया गया',
      'result.rate': 'विनिमय दर',
      'result.saved': '✅ रूपांतरण डेटाबेस में सहेजा गया',
      
      // History
      'history.title': '📊 रूपांतरण इतिहास',
      'history.refresh': 'ताज़ा करें',
      'history.empty': 'अभी तक कोई रूपांतरण इतिहास नहीं है।',
      'history.emptyHelp': 'आपके रूपांतरण यहाँ दिखाई देंगे और डेटाबेस में संग्रहीत किए जाएंगे।',
      'history.showing': 'MySQL डेटाबेस से {{count}} रूपांतरण{{s}} दिखा रहा है',
      'history.fromTo': 'से → तक',
      'history.amount': 'राशि',
      'history.converted': 'परिवर्तित',
      'history.rate': 'दर',
      'history.date': 'तारीख और समय',
      
      // API Status
      'api.connected': '✅ बैकएंड API: MySQL डेटाबेस से जुड़ा | {{count}} मुद्राएँ उपलब्ध',
      'api.disconnected': '❌ बैकएंड API: कनेक्शन टूट गया',
      
      // Errors
      'error.invalidAmount': 'कृपया एक वैध राशि दर्ज करें',
      'error.conversionFailed': 'रूपांतरण विफल',
      'error.connection': 'रूपांतरण के दौरान एक त्रुटि हुई। कृपया अपना कनेक्शन जांचें।',
      'error.currenciesFailed': 'मुद्राएँ लोड करने में विफल। डिफ़ॉल्ट मुद्राओं का उपयोग कर रहे हैं।',
      'error.historyFailed': 'रूपांतरण इतिहास लोड करने में विफल।',
      
      // Common
      'common.search': 'मुद्रा खोजें...',
      'common.noResults': 'कोई मुद्रा नहीं मिली',
      'common.loading': 'लोड हो रहा है...'
    },
    'alerts.createNew': 'नया अलर्ट बनाएं',
'alerts.createAlert': 'अलर्ट बनाएं',
'alerts.creating': 'अलर्ट बना रहे हैं...',
'alerts.condition': 'शर्त',
'alerts.targetRate': 'लक्ष्य दर',
'alerts.above': 'ऊपर',
'alerts.below': 'नीचे',
'alerts.equal': 'बराबर',
'alerts.active': 'सक्रिय',
'alerts.inactive': 'निष्क्रिय',
'alerts.triggered': 'ट्रिगर हो गया',
'alerts.currencyPair': 'मुद्रा जोड़ी',
'alerts.status': 'स्थिति',
'alerts.created': 'बनाया गया',
'alerts.triggered': 'ट्रिगर हुआ',
'alerts.actions': 'कार्य',
'alerts.activate': 'सक्रिय करें',
'alerts.deactivate': 'निष्क्रिय करें',
'alerts.delete': 'हटाएं',
'alerts.reset': 'रीसेट करें',
'alerts.refresh': 'अलर्ट ताज़ा करें',
'alerts.totalAlerts': 'कुल अलर्ट',
'alerts.activeAlerts': 'सक्रिय',
'alerts.triggeredAlerts': 'ट्रिगर हुए',
'alerts.inactiveAlerts': 'निष्क्रिय',
'alerts.noAlerts': 'अभी तक कोई अलर्ट नहीं बना है',
'alerts.noAlertsDesc': 'जब एक्सचेंज दरें आपके लक्ष्य को हिट करें तो अधिसूचित होने के लिए अपना पहला दर अलर्ट बनाएं',
'alerts.createFirstAlert': 'पहला अलर्ट बनाएं',
'alerts.autoCheck': 'अलर्ट हर 30 सेकंड में स्वचालित रूप से जांचे जाते हैं',
'alerts.createSuccess': 'अलर्ट सफलतापूर्वक बनाया गया!',
'alerts.createError': 'अलर्ट बनाने में विफल',
'alerts.fetchError': 'अलर्ट प्राप्त करने में विफल',
'alerts.connectionError': 'कनेक्शन त्रुटि',
'alerts.invalidRate': 'कृपया एक वैध लक्ष्य दर दर्ज करें',
'alerts.activated': 'अलर्ट सफलतापूर्वक सक्रिय किया गया',
'alerts.deactivated': 'अलर्ट सफलतापूर्वक निष्क्रिय किया गया',
'alerts.toggleError': 'अलर्ट टॉगल करने में विफल',
'alerts.deleteConfirm': 'क्या आप वाकई इस अलर्ट को हटाना चाहते हैं?',
'alerts.deleteSuccess': 'अलर्ट सफलतापूर्वक हटाया गया',
'alerts.deleteError': 'अलर्ट हटाने में विफल',
'alerts.resetSuccess': 'अलर्ट सफलतापूर्वक रीसेट किया गया',
'alerts.resetError': 'अलर्ट रीसेट करने में विफल',
'alerts.cancel': 'रद्द करें',
  },
  te: {
    translation: {
      // Navigation
      'nav.converter': '💱 కరెన్సీ కన్వర్టర్',
      'nav.alerts': '🔔 రేట్ అలర్ట్లు',
      'nav.analysis': '📈 వృద్ధి విశ్లేషణ',
      
      // Converter
      'converter.title': '�əs గ్లోబల్ కరెన్సీ కన్వర్టర్',
      'converter.from': 'నుండి కరెన్సీ',
      'converter.to': 'కు కరెన్సీ',
      'converter.amount': 'కన్వర్ట్ చేయవలసిన మొత్తం',
      'converter.amountHelp': 'మీరు కన్వర్ట్ చేయాలనుకుంటున్న {{currency}} లో మొత్తాన్ని నమోదు చేయండి',
      'converter.convertButton': '💰 {{from}} ను {{to}} కు మార్చండి',
      'converter.converting': 'కన్వర్ట్ చేస్తున్నారు...',
      'converter.swap': 'కరెన్సీలను మార్చుకోండి',
      
      // Results
      'result.success': '{{from}} ను {{to}} కు విజయవంతంగా మార్చబడింది',
      'result.rate': 'ఎక్స్ఛేంజ్ రేట్',
      'result.saved': '✅ కన్వర్షన్ డేటాబేస్లో సేవ్ చేయబడింది',
      
      // History
      'history.title': '📊 కన్వర్షన్ హిస్టరీ',
      'history.refresh': 'రిఫ్రెష్ చేయండి',
      'history.empty': 'ఇంకా కన్వర్షన్ హిస్టరీ లేదు.',
      'history.emptyHelp': 'మీ కన్వర్షన్లు ఇక్కడ కనిపిస్తాయి మరియు డేటాబేస్లో నిల్వ చేయబడతాయి.',
      'history.showing': 'MySQL డేటాబేస్ నుండి {{count}} కన్వర్షన్{{s}} చూపిస్తోంది',
      'history.fromTo': 'నుండి → కు',
      'history.amount': 'మొత్తం',
      'history.converted': 'కన్వర్ట్ చేయబడింది',
      'history.rate': 'రేట్',
      'history.date': 'తేదీ & సమయం',
      
      // API Status
      'api.connected': '✅ బ్యాకెండ్ API: MySQL డేటాబేస్కు కనెక్ట్ అయ్యింది | {{count}} కరెన్సీలు అందుబాటులో ఉన్నాయి',
      'api.disconnected': '❌ బ్యాకెండ్ API: డిస్కనెక్ట్ అయ్యింది',
      
      // Errors
      'error.invalidAmount': 'దయచేసి చెల్లుబాటు అయ్యే మొత్తాన్ని నమోదు చేయండి',
      'error.conversionFailed': 'కన్వర్షన్ విఫలమైంది',
      'error.connection': 'కన్వర్షన్ సమయంలో లోపం సంభవించింది. దయచేసి మీ కనెక్షన్ తనిఖీ చేయండి.',
      'error.currenciesFailed': 'కరెన్సీలను లోడ్ చేయడంలో విఫలమైంది. డిఫాల్ట్ కరెన్సీలను ఉపయోగిస్తున్నారు.',
      'error.historyFailed': 'కన్వర్షన్ హిస్టరీని లోడ్ చేయడంలో విఫలమైంది.',
      
      // Common
      'common.search': 'కరెన్సీ శోధించండి...',
      'common.noResults': 'కరెన్సీలు ఏవీ లేవు',
      'common.loading': 'లోడ్ అవుతుంది...'
    },
'alerts.createNew': 'కొత్త అలర్ట్ సృష్టించండి',
'alerts.createAlert': 'అలర్ట్ సృష్టించండి',
'alerts.creating': 'అలర్ట్ సృష్టిస్తోంది...',
'alerts.condition': 'పరిస్థితి',
'alerts.targetRate': 'లక్ష్య రేట్',
'alerts.above': 'పైన',
'alerts.below': 'కింద',
'alerts.equal': 'సమానం',
'alerts.active': 'యాక్టివ్',
'alerts.inactive': 'ఇనాక్టివ్',
'alerts.triggered': 'ట్రిగ్గర్ అయ్యింది',
'alerts.currencyPair': 'కరెన్సీ జత',
'alerts.status': 'స్థితి',
'alerts.created': 'సృష్టించబడింది',
'alerts.triggered': 'ట్రిగ్గర్ అయ్యింది',
'alerts.actions': 'చర్యలు',
'alerts.activate': 'యాక్టివేట్ చేయండి',
'alerts.deactivate': 'డీయాక్టివేట్ చేయండి',
'alerts.delete': 'తొలగించండి',
'alerts.reset': 'రీసెట్ చేయండి',
'alerts.refresh': 'అలర్ట్లను రిఫ్రెష్ చేయండి',
'alerts.totalAlerts': 'మొత్తం అలర్ట్లు',
'alerts.activeAlerts': 'యాక్టివ్',
'alerts.triggeredAlerts': 'ట్రిగ్గర్ అయ్యింది',
'alerts.inactiveAlerts': 'ఇనాక్టివ్',
'alerts.noAlerts': 'ఇంకా అలర్ట్లు ఏవీ లేవు',
'alerts.noAlertsDesc': 'ఎక్స్ఛేంజ్ రేట్లు మీ లక్ష్యాన్ని తాకినప్పుడు నోటిఫై చేయడానికి మీ మొదటి రేట్ అలర్ట్‌ను సృష్టించండి',
'alerts.createFirstAlert': 'మొదటి అలర్ట్ సృష్టించండి',
'alerts.autoCheck': 'అలర్ట్లు ప్రతి 30 సెకన్లకు స్వయంచాలకంగా తనిఖీ చేయబడతాయి',
'alerts.createSuccess': 'అలర్ట్ విజయవంతంగా సృష్టించబడింది!',
'alerts.createError': 'అలర్ట్ సృష్టించడంలో విఫలమైంది',
'alerts.fetchError': 'అలర్ట్లను పొందడంలో విఫలమైంది',
'alerts.connectionError': 'కనెక్షన్ లోపం',
'alerts.invalidRate': 'దయచేసి చెల్లుబాటు అయ్యే లక్ష్య రేట్‌ను నమోదు చేయండి',
'alerts.activated': 'అలర్ట్ విజయవంతంగా యాక్టివేట్ చేయబడింది',
'alerts.deactivated': 'అలర్ట్ విజయవంతంగా డీయాక్టివేట్ చేయబడింది',
'alerts.toggleError': 'అలర్ట్ టోగుల్ చేయడంలో విఫలమైంది',
'alerts.deleteConfirm': 'మీరు ఖచ్చితంగా ఈ అలర్ట్‌ను తొలగించాలనుకుంటున్నారా?',
'alerts.deleteSuccess': 'అలర్ట్ విజయవంతంగా తొలగించబడింది',
'alerts.deleteError': 'అలర్ట్ తొలగించడంలో విఫలమైంది',
'alerts.resetSuccess': 'అలర్ట్ విజయవంతంగా రీసెట్ చేయబడింది',
'alerts.resetError': 'అలర్ట్ రీసెట్ చేయడంలో విఫలమైంది',
'alerts.cancel': 'రద్దు చేయండి',
  }
};

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources,
    fallbackLng: 'en',
    debug: false,
    interpolation: {
      escapeValue: false,
    },
    detection: {
      order: ['localStorage', 'navigator'],
      caches: ['localStorage']
    }
  });
  

export default i18n;