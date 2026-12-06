// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._


/** controller class */
class Controller extends Module{

  val io = IO(new Bundle {
    //TODO: Define IO ports of a the component as stated in the documentation
    val rxd = Input(Bool())
    val reset_n = Input(Bool())
    val cnt_s = Input(UInt(4.W))

    val cnt_en = Output(Bool())
    val valid = Output(Bool())
    })

  // internal variables
  // TODO: Define internal variables (registers and/or wires), if needed

  private val idle :: receiving :: Nil = Enum(2) //finite state definition
  private val state = RegInit(idle) //current state or variable which always remembers which state we are in

  // Registered valid signal
  private val validReg = RegInit(false.B)

  // Default control signals
  io.cnt_en := false.B
  io.valid := validReg

  // Reset handling
  when(io.reset_n) {
    //Reset the Controller
    state := idle
    io.cnt_en := false.B
    validReg := false.B
  }.otherwise {

    validReg := false.B
    switch(state) {

      // IDLE: Wait for start bit
      is(idle) {

        when(!io.rxd) {
          state := receiving
        }
      }

      // RECEIVING: Collect 8 data bits
      is(receiving) {
        io.cnt_en := true.B

        // Counter is 7 before the eighth bit
        when(io.cnt_s === 7.U) {

          validReg := true.B

          //Return to Idle state
          state := idle
        }
      }
    }
  }


}


/** counter class
 * helps us keep track of how many bits have come, but adding 1 everytime we shift a new bit
*/
class Counter extends Module {
  val io = IO(new Bundle {
    val cnt_en = Input(Bool()) // enable signal received from Controller
    val reset_n  = Input(Bool()) // Reset input signal
    val cnt_s  = Output(UInt(4.W))
  })

  private val count_val = RegInit(0.U(4.W)) //counts 0..8, so we need 4 bits (8 is binary 1000)

  when((!io.cnt_en) | io.reset_n) {
    count_val := 0.U
  }.otherwise {
    count_val := count_val + 1.U //adds one to the current counter value on the next clock.
  }
  // Connect internal counter to output
  io.cnt_s := count_val
}

/** shift register class */
class ShiftRegister extends Module {

  val io = IO(new Bundle {
    val rxd = Input(Bool()) // incoming serial bit, at =0 start, move to receiving
    val data = Output(UInt(8.W)) //final output (8bit data)
  })

  // Store the received bits
  private val received_bits = RegInit(0.U(8.W))

  // Shift on every clock cycle
  received_bits := Cat(received_bits(6, 0), io.rxd)

  // Connect register to output
  io.data := received_bits
}

/**
  * The last warm-up task deals with a more complex component. Your goal is to design a serial receiver.
  * It scans an input line (“serial bus”) named rxd for serial transmissions of data bytes. A transmission
  * begins with a start bit ‘0’ followed by 8 data bits. The most significant bit (MSB) is transmitted first.
  * There is no parity bit and no stop bit. After the last data bit has been transferred a new transmission
  * (beginning with a start bit, ‘0’) may immediately follow. If there is no new transmission the bus line
  * goes high (‘1’, this is considered the “idle” bus signal). In this case the receiver waits until the next
  * transmission begins. The outputs of the design are an 8-bit parallel data signal and a valid signal.
  * The valid signal goes high (‘1’) for one clock cycle after the last serial bit has been transmitted,
  * indicating that a new data byte is ready.
  */
class ReadSerial extends Module{

  val io = IO(new Bundle {
    /*
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val rxd = Input(Bool())
    val reset_n = Input(Bool())
    val data = Output(UInt(8.W))
    val valid = Output(Bool())
    })


  // instantiation of modules
  /*
   * TODO: Instantiate the modules that you need
   */
  private val counter = Module(new Counter)
  private val shiftRegister = Module(new ShiftRegister)
  private val controller = Module(new Controller)
  // connections between modules
  /*
   * TODO: connect the signals between the modules
   */

  // Controller connections
  controller.io.rxd := io.rxd
  controller.io.reset_n := io.reset_n
  controller.io.cnt_s := counter.io.cnt_s

  // Counter connections
  counter.io.reset_n := io.reset_n
  counter.io.cnt_en := controller.io.cnt_en

  // ShiftRegister connections
  shiftRegister.io.rxd := io.rxd

  /*
   * TODO: Describe output behaviour based on the input values and the internal signals
   */
  // External outputs
  io.data := shiftRegister.io.data
  io.valid := controller.io.valid


}