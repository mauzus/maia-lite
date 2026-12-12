import 'package:dartchess/dartchess.dart' as dc;
import 'package:flutter_test/flutter_test.dart';
import 'package:maia_chess/main.dart';

import 'fixtures/immediate_maia_preferences.dart';

void main() {
  setUp(() => setImmediateMaiaPreferences({}));

  test('archived recent game keeps the ratings played at, not later updates',
      () async {
    TestWidgetsFlutterBinding.ensureInitialized();
    final controller = GameController();
    controller.startNewGame(
      initialPosition: dc.Chess.initial,
      headers: {'Result': '*'},
      playerSide: dc.Side.white,
      whiteMillis: 0,
      blackMillis: 0,
      incrementMillis: 0,
      timed: false,
    );
    // Mimic _applyAutoEloBotRating: freeze match ratings + headers.
    controller.playerRating = 700;
    controller.matchPlayerRating = 700;
    controller.elo = 780;
    controller.matchElo = 780;
    controller.tree.headers['WhiteElo'] = '700';
    controller.tree.headers['BlackElo'] = '780';

    controller.resign();
    await controller.saveGame();

    // Post-game Elo update + a later re-save (e.g. foreground loss) must not
    // change the archived ratings; headers stay frozen from match start.
    controller.playerRating = 720;
    controller.matchPlayerRating = 720;
    controller.elo = 810;
    controller.matchElo = 810;
    await controller.saveGame();

    expect(await controller.goHome(), isTrue);
    final recent = await ActiveSessionStore.recent();
    expect(recent, hasLength(1));
    expect(recent.single.data['playerRating'], 700);
    expect(recent.single.data['elo'], 780);
  });
}