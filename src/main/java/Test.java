
public class Test {
/*
SAD1
7x19
blue: 0, A
+++++++++++++++++++
+0                +
+              ++++
+                 +
+              ++A+
+               +g+
+++++++++++++++++++
*/

    public void initStateTest(State state) {
        assert state.getCells().length == 7: "Num of col should be 6";
        assert state.getCells()[0].length == 19: "Num of col should be 6";


        assert !state.getCells()[0][0].isFree(): "There should be a wall";
        assert !state.getCells()[0][3].isFree(): "There should be a wall";
        assert !state.getCells()[0][18].isFree(): "There should be a wall";

        assert !state.getCells()[1][1].isFree(): "There is an agent";
        assert state.getCells()[1][1].getAgent().getName() == '0';
        assert state.getCells()[1][1].getAgent().getColor() == Color.Blue;

        assert state.getCells()[2][4].isFree(): "It must be free";


    }

}
