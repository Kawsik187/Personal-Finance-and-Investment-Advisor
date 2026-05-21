class Investment {
  final int investmentId;
  final int userId;
  final String type; // Stock, FD, Mutual Fund
  final double amount;
  final DateTime startDate;
  final String riskLevel; // Low, Medium, High
  final double expectedReturnRate; // Percentage

  Investment({
    required this.investmentId,
    required this.userId,
    required this.type,
    required this.amount,
    required this.startDate,
    required this.riskLevel,
    required this.expectedReturnRate,
  });

  Map<String, dynamic> toJson() {
    return {
      'type': type,
      'amount': amount,
      'riskLevel': riskLevel,
      'expectedReturnRate': expectedReturnRate,
    };
  }

  @override
  String toString() {
    return '$type (\$$amount, Risk: $riskLevel, Expected Return: $expectedReturnRate%)';
  }
}
