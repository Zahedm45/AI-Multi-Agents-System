
public class InitState {



/*
SAD1
6x18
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
        assert state.getCells().length == 6: "Num of col should be 6";
        assert state.getCells()[0].length == 18: "Num of col should be 6";


        assert !state.getCells()[0][0].isFree(): "There should be a wall";
        assert !state.getCells()[0][3].isFree(): "There should be a wall";
        assert !state.getCells()[0][18].isFree(): "There should be a wall";
        assert state.getCells()[0][19]
    }

}
