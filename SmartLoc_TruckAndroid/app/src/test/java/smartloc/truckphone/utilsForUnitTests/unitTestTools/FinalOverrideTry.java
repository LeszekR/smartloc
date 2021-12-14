//package smartloc.truckphone.globals.components.taskRunner;
//
//import org.junit.After;
//import org.junit.Before;
//import org.junit.FixMethodOrder;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.junit.runners.MethodSorters;
//import org.robolectric.RobolectricTestRunner;
//
//import smartloc.truckphone.utilsForInstrTests.utilsForUnitTest.unitTestTools.UnitTestUtils;
//
//import static org.junit.Assert.assertEquals;
//
//// TODO 9: remove class after solving 'final' update for tests
//@RunWith(RobolectricTestRunner.class)
//@FixMethodOrder(MethodSorters.NAME_ASCENDING)
//public class FinalOverrideTry {
//
//    A a = new A();
//    B b = new B();
//    ZA za = new ZA();
//    ZB zb = new ZB();
//
//    // ==============================================================================================
//    @Before
//    public void setUp() throws Exception {
//    }
//
//
//    @After
//    public void tearDown() throws Exception {
//    }
//
//    @Test
//    public void aTest() {
//        assertEquals(100, getX(a));
//
////        assertEquals(55, b.x);
////        assertNotEquals(55, ((A)b).x);
////        assertNotEquals(55, getX(b));
//
////        Whitebox.setInternalState(b, "x", 55L);
//        UnitTestUtils.updateFinalField(b,1,"x", 55L);
//        assertEquals(55, b.x);
//        assertEquals(55, ((A)b).x);
//        assertEquals(55, getX(b));
//    }
//
////    @Test
////    public void zaTest() {
////        assertEquals(100, getX(za));
////
////        assertEquals(55, b.x);
////        assertNotEquals(55, getX(b));
////
////        assertEquals(100, getX(a));
////
////        assertEquals(55, b.x);
////        assertNotEquals(55, getX(b));
////    }
//
//    // =============================================================================================
//    class A {
//        public final long x = 100;
//    }
//    class B extends A {
////        public final long x = 55;
//    }
//    private long getX(A object) {
//        return object.x;
//    }
//
//    // =============================================================================================
//    class Z{}
//    class ZA extends Z {
//        public final long x = 100;
//    }
//    class ZB extends ZA {
//        public final long x = 55;
//    }
////    private long getZX(Z object) {
////        return object.x;
////    }
//}