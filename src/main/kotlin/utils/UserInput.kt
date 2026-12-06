package utils

// Read one of the integer
fun readNextInt(prompt: String): Int {
    while (true) {
        print(prompt)

        val input = readln().trim().toIntOrNull()

        if (input != null) {
            return input
        }

        println("Please enter a valid integer.")
    }
}

// Reads text
fun readNextLine(prompt: String): String {
    print(prompt)
    return readln().trim()
}

// Prevents a empty input
fun readNextRequiredLine(prompt: String): String {
    while (true) {
        val input = readNextLine(prompt)

        if (input.isNotBlank()) {
            return input
        }

        println("This field cannot be empty.")
    }
}

// Reads the positive integer
fun readNextPositiveInt(prompt: String): Int {
    while (true) {
        val input = readNextInt(prompt)

        if (input > 0) {
            return input
        }

        println("Please enter a positive number.")
    }
}

// Prevents any sort of negative numbers
fun readNextNonNegativeInt(prompt: String): Int {
    while (true) {
        val input = readNextInt(prompt)

        if (input >= 0) {
            return input
        }

        println("Please enter zero or a positive number.")
    }
}