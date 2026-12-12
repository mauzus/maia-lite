part of '../main.dart';

// Maia Lite 3M: automatic player Elo tracking against Maia.
//
// The player's rating persists across sessions and updates after every
// completed game with the standard Elo formula R' = R + K*(S - E). The bot
// plays at a uniformly random rating within 25 points of the player rating.
// The rating update always uses the bot rating actually played. Rating bounds
// come from lib/src/maia.dart.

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

/// Picks the bot rating for a new game: a uniformly random integer in the
/// 50-point window [playerRating - 25, playerRating + 25], clamped to the
/// shared Maia rating bounds. Maia ratings are arbitrary integers, so the
/// window is not restricted to the old 100-point brackets.
int pickMaiaBotRating(int playerRating, Random random) {
  final minRating = (playerRating - 25).clamp(maiaMinimumRating, maiaMaximumRating);
  final maxRating = (playerRating + 25).clamp(maiaMinimumRating, maiaMaximumRating);
  return minRating + random.nextInt(maxRating - minRating + 1);
}