part of '../main.dart';

// Maia Lite 3M: automatic player Elo tracking against Maia.
//
// The player's rating persists across sessions and updates after every
// completed game with the standard Elo formula R' = R + K*(S - E). The bot
// plays at the 100-point bracket the player is approaching (player rating +
// 50, floored), plus a small ~10-point random variation. The rating update
// always uses the bot rating actually played. Rating bounds and the step come
// from lib/src/maia.dart.

const autoEloPreferenceKey = 'maiaLiteAutoEloV1';
const playerEloPreferenceKey = 'maiaLitePlayerEloV1';
// New players start at the Maia minimum so rated matchmaking is approachable
// and the rating can climb from the bottom instead of starting mid-pack.
const playerEloDefaultRating = maiaMinimumRating;
const playerEloKFactor = 25;

int clampPlayerElo(int rating) =>
    rating.clamp(maiaMinimumRating, maiaMaximumRating);

double expectedScoreAgainstMaia(int playerRating, int botRating) =>
    1 / (1 + pow(10.0, (botRating - playerRating) / 400));

/// Standard Elo update; the score is 1 for a win, 0.5 for a draw, 0 for a
/// loss, always measured against the bot rating that was actually used.
int updatePlayerElo({
  required int playerRating,
  required int botRating,
  required double score,
}) {
  final expected = expectedScoreAgainstMaia(playerRating, botRating);
  return clampPlayerElo(
    (playerRating + playerEloKFactor * (score - expected)).round(),
  );
}

/// Picks the bot rating for a new game: the 100-point bracket the player is
/// approaching (player rating + 50, floored to a bracket), clamped to the
/// shared Maia rating bounds, plus a small ~10-point random variation.
int pickMaiaBotRating(int playerRating, Random random) {
  final base = ((playerRating + 50) ~/ maiaRatingStep) * maiaRatingStep;
  final jitter = random.nextInt(21) - 10;
  return clampPlayerElo(base + jitter);
}