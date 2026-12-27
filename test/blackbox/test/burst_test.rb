# frozen_string_literal: true

require 'helper'
require 'net/http'

class BurstTest < Minitest::Test
  def test_answers_to_queries_do_not_count_as_a_flood
    game = FakeServer.new(2723)
    40.times do
      game.heartbeat(BURST, statechanged: 1)
      sleep 0.1
    end
    sleep 1
    game.queries.clear

    game.heartbeat(BURST, statechanged: 1)
    refute_nil game.next_query(2)
    refute_match(/reason="flood"/, Net::HTTP.get(URI("http://#{BURST}:9300/metrics")))
  ensure
    game&.close
  end
end
