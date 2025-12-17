import 'package:connectivity_plus/connectivity_plus.dart';

class ConnectivityService {
  static final ConnectivityService _instance = ConnectivityService._init();
  final Connectivity _connectivity = Connectivity();

  bool _isOnline = true;

  ConnectivityService._init();

  factory ConnectivityService() {
    return _instance;
  }

  bool get isOnline => _isOnline;

  Future<void> init() async {
    // Check initial connectivity
    final result = await _connectivity.checkConnectivity();
    _isOnline = result != ConnectivityResult.none;

    // Listen to connectivity changes
    _connectivity.onConnectivityChanged.listen((result) {
      _isOnline = result != ConnectivityResult.none;
    });
  }
}
