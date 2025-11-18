package be.kdg.platform.telemetry.telemetry.domain.valueObjects;

import java.util.Objects;

/**
 * Per-move evaluation information used for training ML models.
 *
 *   {bestMoveJson} – move recommended by strong MCTS/search</li>
 *   {searchDepth} – depth of the search</li>
 *   {mctsVisits} – number of simulations/visits</li>
 *   {gameOutcome} – final outcome from the actor's perspective (-1 loss, 0 draw, +1 win), filled after game end
 *   {visitCount} – how often this state has been visited
 */
public record EvaluationData(
        String bestMoveJson,
        int searchDepth,
        int mctsVisits,
        int gameOutcome,
        int visitCount
) {
    public EvaluationData {
        Objects.requireNonNull(bestMoveJson, "bestMoveJson cannot be null");
    }

    public EvaluationData withUpdatedOutcome(int newGameOutcome) {
        return new EvaluationData(
                bestMoveJson,
                searchDepth,
                mctsVisits,
                newGameOutcome,
                visitCount + 1
        );
    }
}