// ADS I Class Project
// Pipelined RISC-V Core with Hazard Detection and Resolution
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 10/31/2025 by Tobias Jauch (tobias.jauch@rptu.de)

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec

import Assignment02._

// Test ADD operation
class ALUAddTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Add_Tester" should "test ADD operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.ADD)

      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(10.U)
      dut.io.aluResult.expect(20.U)
      dut.clock.step(1)

      //ToDo: add more test cases for ADD operation

      //0+0=0
      dut.io.operandA.poke(0.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      //10+0=10
      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(10.U)
      dut.clock.step(1)

      //A 32-bit Unsigned word ranges from 0 to 4,294,967,295
      //A 32-bit Signed word ranges from −2,147,483,648 to +2,147,483,647.

      // Add Maximum Unsigned with zero
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // Unsigned overflow
      // 4294967295 + 1 = 0 (modulo 2^32)
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(1.U)
      dut.io.operation.poke(ALUOp.ADD)
      dut.io.aluResult.expect(0.U)

      // Test 3: Signed maximum + 1
      // 2147483647 + 1 = 2147483648
      dut.io.operandA.poke("h7FFFFFFF".U)
      dut.io.operandB.poke(1.U)
      dut.io.operation.poke(ALUOp.ADD)
      dut.io.aluResult.expect("h80000000".U)

      // Test 4: Two maximum unsigned values
      // 4294967295 + 4294967295 = 4294967294 (modulo 2^32)
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.operation.poke(ALUOp.ADD)
      dut.io.aluResult.expect("hFFFFFFFE".U)
    }
  }
}

// ---------------------------------------------------
// ToDo: Add test classes for all other ALU operations
//---------------------------------------------------

class ALUSubTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Add_Tester" should "test ADD operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.SUB)

      // Normal subtraction
      dut.io.operandA.poke(20.U)
      dut.io.operandB.poke(5.U)
      dut.io.aluResult.expect(15.U)
      dut.clock.step(1)

      // Equal operands
      dut.io.operandA.poke(15.U)
      dut.io.operandB.poke(15.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Subtraction with zero
      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(10.U)
      dut.clock.step(1)

      // Subtract 1 from zero 0-1=4294967295
      dut.io.operandA.poke(0.U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // Signed Boundry 2147483648(Min)-1=2147483647(Max)
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect("h7FFFFFFF".U)
      dut.clock.step(1)

    }
  }
}

class ALUAndTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_And_Tester" should "test AND operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.AND)

      // Normal AND operation
      dut.io.operandA.poke("b1010".U)
      dut.io.operandB.poke("b1100".U)
      dut.io.aluResult.expect("b1000".U)
      dut.clock.step(1)

      // AND with zero
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // AND with all ones
      dut.io.operandA.poke("h12345678".U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.aluResult.expect("h12345678".U)
      dut.clock.step(1)

      // Alternating bits with no overlap
      dut.io.operandA.poke("hAAAAAAAA".U)
      dut.io.operandB.poke("h55555555".U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

    }
  }
}

class ALUOrTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Or_Tester" should "test OR operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.OR)

      // Normal OR operation
      dut.io.operandA.poke("b1100".U)
      dut.io.operandB.poke("b1010".U)
      dut.io.aluResult.expect("b1110".U)
      dut.clock.step(1)

      // OR with zero
      dut.io.operandA.poke("h55555555".U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect("h55555555".U)
      dut.clock.step(1)

      // OR with all ones
      dut.io.operandA.poke("h12345678".U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // random test case
      dut.io.operandA.poke(100.U)
      dut.io.operandB.poke(200.U)
      dut.io.aluResult.expect(236.U)
      dut.clock.step(1)
    }
  }
}

class ALUXorTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Xor_Tester" should "test XOR operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.XOR)

      // Normal XOR operation
      dut.io.operandA.poke("b1100".U)
      dut.io.operandB.poke("b1010".U)
      dut.io.aluResult.expect("b0110".U)
      dut.clock.step(1)

      // XOR with zero
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // Equal operands
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Alternating Bits test case
      dut.io.operandA.poke("hAAAAAAAA".U)
      dut.io.operandB.poke("h55555555".U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // random test case
      dut.io.operandA.poke(100.U)
      dut.io.operandB.poke(200.U)
      dut.io.aluResult.expect(172.U)
      dut.clock.step(1)
    }
  }
}

class ALUSllTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sll_Tester" should "test SLL operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.SLL)

      // Normal shift
      dut.io.operandA.poke(5.U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect(10.U)
      dut.clock.step(1)

      // Shift by zero
      dut.io.operandA.poke(5.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(5.U)
      dut.clock.step(1)

      // Maximum shift
      dut.io.operandA.poke(1.U)
      dut.io.operandB.poke(31.U)
      dut.io.aluResult.expect("h80000000".U)
      dut.clock.step(1)

      // Overflow
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Only the lowest 5 bits are used
      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(34.U)
      dut.io.aluResult.expect(40.U)
      dut.clock.step(1)
    }
  }
}

class ALUSrlTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Srl_Tester" should "test SRL operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.SRL)

      // Normal shift
      dut.io.operandA.poke(40.U)
      dut.io.operandB.poke(2.U)
      dut.io.aluResult.expect(10.U)
      dut.clock.step(1)

      // Shift by zero
      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(10.U)
      dut.clock.step(1)

      // Maximum shift
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke(31.U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // Zero is inserted at MSB
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect("h7FFFFFFF".U)
      dut.clock.step(1)

      // Wraparound
      dut.io.operandA.poke(80.U)
      dut.io.operandB.poke(32.U)
      dut.io.aluResult.expect(80.U)
      dut.clock.step(1)

      // Only the lowest 5 bits are used
      dut.io.operandA.poke(80.U)
      dut.io.operandB.poke(34.U)
      dut.io.aluResult.expect(20.U)
      dut.clock.step(1)

    }
  }
}

class ALUSraTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sra_Tester" should "test SRA operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.SRA)

      // Positive number
      dut.io.operandA.poke(20.U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect(10.U)
      dut.clock.step(1)

      // Negative number (-8 >> 2 = -2)
      dut.io.operandA.poke("hFFFFFFF8".U)
      dut.io.operandB.poke(2.U)
      dut.io.aluResult.expect("hFFFFFFFE".U)
      dut.clock.step(1)

      // Shift by zero
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect("h80000000".U)
      dut.clock.step(1)

      // Maximum shift
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke(31.U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // Only the lowest 5 bits are used
      dut.io.operandA.poke("hFFFFFFF8".U)
      dut.io.operandB.poke(34.U)
      dut.io.aluResult.expect("hFFFFFFFE".U)
      dut.clock.step(1)

    }
  }
}

class ALUSltTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Slt_Tester" should "test SLT operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.SLT)

      // A < B
      dut.io.operandA.poke(2.U)
      dut.io.operandB.poke(3.U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // A > B
      dut.io.operandA.poke(3.U)
      dut.io.operandB.poke(2.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Equal operands
      dut.io.operandA.poke(3.U)
      dut.io.operandB.poke(3.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Negative vs positive (-1 < 5)
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(1.U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // Two negative numbers (-2 < -1)
      dut.io.operandA.poke("hFFFFFFFE".U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // random test case
      dut.io.operandA.poke(0.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Min negative < max positive
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke("h7FFFFFFF".U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // Max positive is not less than min negative
      dut.io.operandA.poke("h7FFFFFFF".U)
      dut.io.operandB.poke("h80000000".U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

    }
  }
}

class ALUSltuTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sltu_Tester" should "test SLTU operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.SLTU)

      // A < B
      dut.io.operandA.poke(2.U)
      dut.io.operandB.poke(3.U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // A > B
      dut.io.operandA.poke(3.U)
      dut.io.operandB.poke(2.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Equal operands
      dut.io.operandA.poke(3.U)
      dut.io.operandB.poke(3.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Maximum unsigned vs small number
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke(5.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Minimum vs maximum unsigned
      dut.io.operandA.poke(0.U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.aluResult.expect(1.U)
      dut.clock.step(1)

      // random test case
      dut.io.operandA.poke("h80000000".U)
      dut.io.operandB.poke("h7FFFFFFF".U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)
    }
  }
}

class ALUPassbTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Passb_Tester" should "test PASSB operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operation.poke(ALUOp.PASSB)

      // Normal operation
      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(20.U)
      dut.io.aluResult.expect(20.U)
      dut.clock.step(1)

      // Operand B is zero
      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(0.U)
      dut.io.aluResult.expect(0.U)
      dut.clock.step(1)

      // Maximum operand B
      dut.io.operandA.poke(0.U)
      dut.io.operandB.poke("hFFFFFFFF".U)
      dut.io.aluResult.expect("hFFFFFFFF".U)
      dut.clock.step(1)

      // Operand A must not affect the result
      dut.io.operandA.poke("hFFFFFFFF".U)
      dut.io.operandB.poke("hAAAAAAAA".U)
      dut.io.aluResult.expect("hAAAAAAAA".U)
      dut.clock.step(1)
    }
  }
}