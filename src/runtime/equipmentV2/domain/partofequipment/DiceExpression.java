package runtime.equipmentV2.domain.partofequipment;

import runtime.equipmentV2.domain.exception.InvalidDiceExpressionException;

public record DiceExpression (int count, int sides, int bonus) {

    public DiceExpression {

        if(count < 1 || sides < 2 || bonus < 0) {
            throw new InvalidDiceExpressionException();
        }
    }

    public static DiceExpression withoutBonus(int count, int sides){
        return new DiceExpression(count, sides, 0);
    }

    public static DiceExpression withBonus(int count, int sides, int bonus){
        return new DiceExpression(count, sides, bonus);
    }

    public String valueToString(){
        String base = count + "d"+ sides;
        String appliedBonus = count + "d" + sides + "+" + bonus;
        return bonus == 0 ? base : appliedBonus;

    }


}
