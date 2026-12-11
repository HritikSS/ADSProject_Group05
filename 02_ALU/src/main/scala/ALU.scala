// ADS I Class Project
// Assignment 02: Arithmetic Logic Unit and UVM Testbench
//
// Chair of Electronic Design Automation, RPTU University Kaiserslautern-Landau
// File created on 09/21/2025 by Tharindu Samarakoon (gug75kex@rptu.de)
// File updated on 10/29/2025 by Tobias Jauch (tobias.jauch@rptu.de)

package Assignment02

import chisel3._
import chisel3.util._
import chisel3.experimental.ChiselEnum

//ToDo: define AluOp Enum
object ALUOp extends ChiselEnum {
  val ADD, SUB, AND, OR, XOR, SLL, SRL, SRA, SLT, SLTU, PASSB = Value
}

class ALU extends Module {
  
  val io = IO(new Bundle {
    //ToDo: define IOs
    val operandA  = Input(UInt(32.W))
    val operandB  = Input(UInt(32.W))
    val operation = Input(ALUOp())
    val aluResult = Output(UInt(32.W))
  })

  // Default: any unspecified operation gives 0
  io.aluResult := 0.U

  // Only lower 5 bits of operand B is shiftamount
  val shift_amt = io.operandB(4, 0)
  //ToDo: implement ALU functionality according to the task specification

  switch(io.operation) {
    is(ALUOp.ADD)   { io.aluResult := io.operandA + io.operandB }  // modulo-232 wraparound, '+' wraps, carry dropped
    is(ALUOp.SUB)   { io.aluResult := io.operandA - io.operandB }  // modulo-232 wraparound, '-' wraps
    is(ALUOp.AND)   { io.aluResult := io.operandA & io.operandB }
    is(ALUOp.OR)    { io.aluResult := io.operandA | io.operandB }
    is(ALUOp.XOR)   { io.aluResult := io.operandA ^ io.operandB }
    is(ALUOp.SLL)   { io.aluResult := io.operandA << shift_amt }
    is(ALUOp.SRL)   { io.aluResult := io.operandA >> shift_amt }
    // SRA copies sign bit to the vacant places, operandA is UInt we need to interpret it in 2's complement using .asSInt
    // The result of SRA is in SInt, we need to convert it to UInt to assign it to aluResult using .asUInt
    is(ALUOp.SRA)   { io.aluResult := (io.operandA.asSInt >> shift_amt).asUInt }
    // signed compare, UInt converts Boolean result to Unsigned Integer because aluResult is UInt
    is(ALUOp.SLT)   { io.aluResult := (io.operandA.asSInt < io.operandB.asSInt).asUInt }
    is(ALUOp.SLTU)  { io.aluResult := (io.operandA < io.operandB).asUInt }          // unsigned compare
    is(ALUOp.PASSB) { io.aluResult := io.operandB }
  }
}
