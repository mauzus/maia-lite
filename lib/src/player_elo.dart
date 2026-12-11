part of '../main.dart';

// Maia Lite 3M: automatic player Elo tracking against Maia.
//
// The player's rating persists across sessions and updates after every
// completed game with the standard Elo formula R' = R + K*(S - E). Maia only
// ever plays at a rating that is a multiple of the shared 100-point step: the
// two brackets surrounding the player's current rating, chosen at random when
// the game starts. The rating update always uses the bot rating actually
// played. Rating bounds and the step come from lib/src/maia.dart.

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

/// Picks the bot rating for a new game: a random choice of the two
/// 100-point brackets surrounding the player's rating, clamped to the
/// shared Maia rating bounds.
int pickMaiaBotRating(int playerRating, Random random) {
  final lower = (playerRating ~/ maiaRatingStep) * maiaRatingStep;
  final upper = lower + maiaRatingStep;
  final candidates = <int>[
    clampPlayerElo(lower),
    clampPlayerElo(upper),
  ];
  return candidates[random.nextInt(candidates.length)];
}